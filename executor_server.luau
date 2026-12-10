-- Server-side executor wiring (runs in Studio Edit mode via execute_luau).
-- 1) Enable server loadstring, 2) create RemoteFunction, 3) add server Script,
-- 4) point the existing client LocalScript at the RemoteFunction.
local sss = game:GetService("ServerScriptService")
local ssRes, ssErr = pcall(function()
	sss.LoadStringEnabled = true
end)

local ReplicatedStorage = game:GetService("ReplicatedStorage")

-- 2) RemoteFunction
local oldRemote = ReplicatedStorage:FindFirstChild("ExecuteRemote")
if oldRemote then
	oldRemote:Destroy()
end
local remote = Instance.new("RemoteFunction")
remote.Name = "ExecuteRemote"
remote.Parent = ReplicatedStorage

-- 3) Server script
local oldServer = sss:FindFirstChild("ExecutorServer")
if oldServer then
	oldServer:Destroy()
end
local serverScript = Instance.new("Script")
serverScript.Name = "ExecutorServer"
serverScript.Parent = sss
serverScript.Source = [[
local remote = game:GetService("ReplicatedStorage"):WaitForChild("ExecuteRemote")

remote.OnServerInvoke = function(player, code)
	if type(code) ~= "string" then
		return { ok = false, result = "Error: code must be a string" }
	end
	local chunk, err = loadstring(code)
	if not chunk then
		return { ok = false, result = "Syntax error: " .. tostring(err) }
	end
	local ok, res = pcall(chunk)
	if ok then
		return { ok = true, result = tostring(res) }
	else
		return { ok = false, result = "Runtime error: " .. tostring(res) }
	end
end
]]

-- 4) Client LocalScript
local gui = game.StarterGui:FindFirstChild("Executor")
local clientScript = gui and gui:FindFirstChild("ExecutorScript")
if clientScript then
	clientScript.Source = [[
local gui = script.Parent
local frame = gui:WaitForChild("Frame")
local codeBox = frame:WaitForChild("TextBox")
local execBtn = frame:WaitForChild("Execute")
local openBtn = gui:WaitForChild("Open")
local closeBtn = gui:WaitForChild("Close")

local remote = game:GetService("ReplicatedStorage"):WaitForChild("ExecuteRemote")

local output = gui:FindFirstChild("Output")
if not output then
	output = Instance.new("TextLabel")
	output.Name = "Output"
	output.Size = UDim2.new(0.994, 0, 0.12, 0)
	output.Position = UDim2.new(0.003, 0, 0.82, 0)
	output.BackgroundColor3 = Color3.fromRGB(16, 16, 18)
	output.BackgroundTransparency = 0.15
	output.TextColor3 = Color3.fromRGB(200, 220, 200)
	output.Font = Enum.Font.Code
	output.TextSize = 14
	output.TextXAlignment = Enum.TextXAlignment.Left
	output.TextYAlignment = Enum.TextYAlignment.Top
	output.TextWrapped = true
	output.Text = ""
	output.Visible = false
	output.Parent = gui
end

local function execute(code)
	local okInvoke, out = pcall(function()
		return remote:InvokeServer(code)
	end)
	if not okInvoke then
		output.Text = "Invoke error: " .. tostring(out)
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
		output.Visible = true
		print("[Executor] " .. output.Text)
		return
	end
	if out and out.ok then
		output.Text = out.result
		output.TextColor3 = Color3.fromRGB(140, 220, 140)
	elseif out then
		output.Text = out.result
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
	else
		output.Text = "No response from server"
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
	end
	output.Visible = true
	print("[Executor] " .. output.Text)
end

execBtn.MouseButton1Click:Connect(function()
	execute(codeBox.Text)
end)

openBtn.MouseButton1Click:Connect(function()
	frame.Visible = false
	output.Visible = false
	openBtn.Visible = false
	closeBtn.Visible = true
end)

closeBtn.MouseButton1Click:Connect(function()
	frame.Visible = true
	openBtn.Visible = true
	closeBtn.Visible = false
end)
]]
end

local loadstringStatus = "LoadStringEnabled: " .. tostring(ssRes)
if not ssRes then
	loadstringStatus = loadstringStatus .. " (error: " .. tostring(ssErr) .. ")"
end

return loadstringStatus .. " | RemoteFunction 'ExecuteRemote' + server 'ExecutorServer' wired; client 'ExecutorScript' updated."
