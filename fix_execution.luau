-- Fix execution: replace the server's broken loadstring with a command dispatcher,
-- and convert the client snippets into server commands (no loadstring anywhere).
local sss = game:GetService("ServerScriptService")

-- 1) Server "Server" script: command dispatcher + preserve RigRemote handler
local server = sss:FindFirstChild("Server")
if server then
	server.Source = [[
local remote = game:GetService("ReplicatedStorage"):WaitForChild("Remote")
local Players = game:GetService("Players")

local function helpText()
	return "Commands: print <text> | warn <text> | walkspeed <n> | jumppower <n> | teleport <x> <y> <z> | destroy <name> | respawn | wait <n> | help"
end

local function parse(input)
	local parts = {}
	for w in string.gmatch(input, "%S+") do
		table.insert(parts, w)
	end
	return parts
end

remote.OnServerInvoke = function(player, code)
	local parts = parse(type(code) == "string" and code or "")
	local cmd = (parts[1] or ""):lower()

	if cmd == "help" or cmd == "" then
		return { ok = true, result = helpText() }
	elseif cmd == "print" then
		local msg = table.concat(parts, " ", 2)
		print(msg)
		return { ok = true, result = msg ~= "" and msg or "(empty)" }
	elseif cmd == "warn" then
		local msg = table.concat(parts, " ", 2)
		warn(msg)
		return { ok = true, result = msg ~= "" and msg or "(empty)" }
	elseif cmd == "walkspeed" then
		local n = tonumber(parts[2])
		local hum = player.Character and player.Character:FindFirstChildOfClass("Humanoid")
		if n and hum then
			hum.WalkSpeed = n
			return { ok = true, result = "WalkSpeed set to " .. n }
		end
		return { ok = false, result = "Usage: walkspeed <number>" }
	elseif cmd == "jumppower" then
		local n = tonumber(parts[2])
		local hum = player.Character and player.Character:FindFirstChildOfClass("Humanoid")
		if n and hum then
			hum.UseJumpPower = true
			hum.JumpPower = n
			return { ok = true, result = "JumpPower set to " .. n }
		end
		return { ok = false, result = "Usage: jumppower <number>" }
	elseif cmd == "teleport" then
		local x, y, z = tonumber(parts[2]), tonumber(parts[3]), tonumber(parts[4])
		local hrp = player.Character and player.Character:FindFirstChild("HumanoidRootPart")
		if x and y and z and hrp then
			hrp.CFrame = hrp.CFrame + Vector3.new(x, y, z)
			return { ok = true, result = "Teleported by " .. x .. "," .. y .. "," .. z }
		end
		return { ok = false, result = "Usage: teleport <x> <y> <z>" }
	elseif cmd == "destroy" then
		local name = parts[2]
		local obj = name and workspace:FindFirstChild(name)
		if obj then
			obj:Destroy()
			return { ok = true, result = "Destroyed " .. name }
		end
		return { ok = false, result = "Not found: " .. tostring(name) }
	elseif cmd == "respawn" then
		player:LoadCharacter()
		return { ok = true, result = "Respawned " .. player.Name }
	elseif cmd == "wait" then
		local n = tonumber(parts[2]) or 1
		task.wait(n)
		return { ok = true, result = "Waited " .. n .. "s" }
	end

	return { ok = false, result = "Unknown command. " .. helpText() }
end

local rigRemote = game:GetService("ReplicatedStorage"):WaitForChild("RigRemote")

rigRemote.OnServerInvoke = function(player, rigType)
	if rigType ~= "R6" and rigType ~= "R15" then
		return { ok = false, result = "Error: invalid rig type (expected R6 or R15)" }
	end

	local okSwitch, err = pcall(function()
		local description
		local oldChar = player.Character
		local okDesc, desc = pcall(function()
			return Players:GetHumanoidDescriptionFromCharacter(oldChar)
		end)
		if okDesc and desc then
			description = desc
		else
			description = Players:GetHumanoidDescriptionFromUserId(player.UserId)
		end

		local newChar = Players:CreateHumanoidModelFromDescription(
			description,
			Enum.HumanoidRigType[rigType]
		)

		if oldChar then
			newChar:PivotTo(oldChar:GetPivot())
			local animate = oldChar:FindFirstChild("Animate")
			if animate then
				animate:Clone().Parent = newChar
			end
		end

		player.Character = newChar
		newChar.Parent = workspace
	end)

	if okSwitch then
		return { ok = true, result = "Switched " .. player.Name .. " to " .. rigType }
	else
		return { ok = false, result = "Runtime error: " .. tostring(err) }
	end
end
]]
end

-- 2) Client "Script": convert snippets to server commands (surgical, literal replace)
local gui = game.StarterGui:FindFirstChild("Executor")
if gui then
	local cs
	for _, c in ipairs(gui:GetChildren()) do
		if c:IsA("LocalScript") then
			cs = c
			break
		end
	end
	if cs then
		local function replaceLiteral(s, old, new)
			local out = {}
			local pos = 1
			while true do
				local a, b = string.find(s, old, pos, true)
				if not a then
					break
				end
				table.insert(out, string.sub(s, pos, a - 1))
				table.insert(out, new)
				pos = b + 1
			end
			table.insert(out, string.sub(s, pos))
			return table.concat(out)
		end

		local src = cs.Source
		local reps = {
			{ [[print('hello world')]], [[print hello world]] },
			{ [[warn('something went wrong')]], [[warn something went wrong]] },
			{ [[game.Players.LocalPlayer.Character.Humanoid.WalkSpeed = 100]], [[walkspeed 100]] },
			{ [[game.Players.LocalPlayer.Character.Humanoid.UseJumpPower = true; game.Players.LocalPlayer.Character.Humanoid.JumpPower = 150]], [[jumppower 150]] },
			{ [[game.Players.LocalPlayer.Character.HumanoidRootPart.CFrame += Vector3.new(0, 50, 0)]], [[teleport 0 50 0]] },
			{ [[workspace.Part:Destroy()]], [[destroy Part]] },
			{ [[game.Players.LocalPlayer:LoadCharacter()]], [[respawn]] },
			{ [[task.wait(1)]], [[wait 1]] },
		}
		for _, r in ipairs(reps) do
			src = replaceLiteral(src, r[1], r[2])
		end
		cs.Source = src
	end
end

return "Server dispatcher + client snippets converted"
