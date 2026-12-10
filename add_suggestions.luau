-- Add mouse-clickable command Suggestions to the Executor GUI, and replace the
-- broken loadstring server with a working command dispatcher.
local sss = game:GetService("ServerScriptService")
local rs = game:GetService("ReplicatedStorage")
local gui = game.StarterGui:FindFirstChild("Executor")
if not gui then
	return "ERROR: Executor not found"
end

-- 1) Server: command dispatcher (no loadstring)
local server = sss:FindFirstChild("ExecutorServer")
if not server then
	server = Instance.new("Script")
	server.Name = "ExecutorServer"
	server.Parent = sss
end
server.Source = [[
local remote = game:GetService("ReplicatedStorage"):WaitForChild("ExecuteRemote")

local function helpText()
	return "Commands: help | print <text> | spawnpart | kill | speed <n> | gravity <n>"
end

remote.OnServerInvoke = function(player, code)
	local input = type(code) == "string" and code or ""
	local parts = {}
	for w in string.gmatch(input, "%S+") do
		table.insert(parts, w)
	end
	local cmd = (parts[1] or ""):lower()

	if cmd == "help" or cmd == "" then
		return { ok = true, result = helpText() }
	elseif cmd == "print" then
		local msg = table.concat(parts, " ", 2)
		return { ok = true, result = msg ~= "" and msg or "(empty)" }
	elseif cmd == "spawnpart" then
		local p = Instance.new("Part")
		p.Size = Vector3.new(4, 4, 4)
		p.Position = Vector3.new(0, 5, 0)
		p.Anchored = true
		p.Parent = workspace
		return { ok = true, result = "Part spawned at 0,5,0" }
	elseif cmd == "kill" then
		local char = player and player.Character
		local hum = char and char:FindFirstChildOfClass("Humanoid")
		if hum then
			hum.Health = 0
			return { ok = true, result = "Killed " .. player.Name }
		end
		return { ok = false, result = "No character found" }
	elseif cmd == "speed" then
		local n = tonumber(parts[2])
		local char = player and player.Character
		local hum = char and char:FindFirstChildOfClass("Humanoid")
		if n and hum then
			hum.WalkSpeed = n
			return { ok = true, result = "WalkSpeed set to " .. n }
		end
		return { ok = false, result = "Usage: speed <number>" }
	elseif cmd == "gravity" then
		local n = tonumber(parts[2])
		if n then
			workspace.Gravity = n
			return { ok = true, result = "Gravity set to " .. n }
		end
		return { ok = false, result = "Usage: gravity <number>" }
	end

	return { ok = false, result = "Unknown command. " .. helpText() }
end
]]

-- 2) Reposition Output so Suggestions fit above the bottom bar
local output = gui:FindFirstChild("Output")
if output then
	output.Position = UDim2.new(0.003, 0, 0.78, 0)
	output.Size = UDim2.new(0.994, 0, 0.115, 0)
end

-- 3) Suggestions row (clickable buttons)
local sg = gui:FindFirstChild("Suggestions")
if sg then sg:Destroy() end
sg = Instance.new("Frame")
sg.Name = "Suggestions"
sg.Position = UDim2.new(0.003, 0, 0.90, 0)
sg.Size = UDim2.new(0.994, 0, 0.04, 0)
sg.BackgroundTransparency = 1
sg.Parent = gui

local layout = Instance.new("UIListLayout")
layout.FillDirection = Enum.FillDirection.Horizontal
layout.Padding = UDim.new(0, 6)
layout.SortOrder = Enum.SortOrder.LayoutOrder
layout.Parent = sg

local suggestions = {
	{ label = "Help", cmd = "help" },
	{ label = "Spawn Part", cmd = "spawnpart" },
	{ label = "Kill", cmd = "kill" },
	{ label = "Speed 32", cmd = "speed 32" },
	{ label = "Gravity 100", cmd = "gravity 100" },
}

for i, s in ipairs(suggestions) do
	local b = Instance.new("TextButton")
	b.Name = "Sug" .. i
	b.Size = UDim2.new(0, 90, 1, 0)
	b.Text = s.label
	b.BackgroundColor3 = Color3.fromRGB(45, 45, 52)
	b.TextColor3 = Color3.fromRGB(220, 220, 220)
	b.Font = Enum.Font.SourceSansBold
	b.TextSize = 13
	b.LayoutOrder = i
	b:SetAttribute("cmd", s.cmd)
	b.Parent = sg
end

-- 4) Client script: wire suggestions + execute + toggle
local cs
for _, c in ipairs(gui:GetChildren()) do
	if c:IsA("LocalScript") then
		cs = c
		break
	end
end
if not cs then
	cs = Instance.new("LocalScript")
	cs.Name = "ExecutorScript"
	cs.Parent = gui
end
cs.Source = [[
local gui = script.Parent
local frame = gui:WaitForChild("Frame")
local codeBox = frame:WaitForChild("TextBox")
local execBtn = frame:WaitForChild("Execute")
local openBtn = gui:WaitForChild("Open")
local closeBtn = gui:WaitForChild("Close")
local output = gui:WaitForChild("Output")
local sg = gui:WaitForChild("Suggestions")

local remote = game:GetService("ReplicatedStorage"):WaitForChild("ExecuteRemote")

local function execute(code)
	local okInvoke, out = pcall(function()
		return remote:InvokeServer(code)
	end)
	if not okInvoke then
		output.Text = "Error: " .. tostring(out)
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
	elseif out and out.ok then
		output.Text = out.result
		output.TextColor3 = Color3.fromRGB(140, 220, 140)
	else
		output.Text = out and out.result or "No response"
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
	end
	output.Visible = true
end

execBtn.MouseButton1Click:Connect(function()
	execute(codeBox.Text)
end)

for _, b in ipairs(sg:GetChildren()) do
	if b:IsA("TextButton") then
		b.MouseButton1Click:Connect(function()
			local cmd = b:GetAttribute("cmd")
			if cmd then
				codeBox.Text = cmd
				execute(cmd)
			end
		end)
	end
end

openBtn.MouseButton1Click:Connect(function()
	frame.Visible = false
	sg.Visible = false
	output.Visible = false
	openBtn.Visible = false
	closeBtn.Visible = true
end)

closeBtn.MouseButton1Click:Connect(function()
	frame.Visible = true
	sg.Visible = true
	openBtn.Visible = true
	closeBtn.Visible = false
end)
]]

return "Suggestions row + command dispatcher added"
