-- Wire the EXISTING StarterGui.Executor ScreenGui with an execute script.
-- Replaces any previous ExecutorScript, then adds a fresh LocalScript.
local gui = game.StarterGui:FindFirstChild("Executor")
if not gui then
	return "ERROR: 'Executor' ScreenGui not found in StarterGui"
end

local existing = gui:FindFirstChild("ExecutorScript")
if existing then
	existing:Destroy()
end

local scriptObj = Instance.new("LocalScript")
scriptObj.Name = "ExecutorScript"
scriptObj.Parent = gui

scriptObj.Source = [[
local gui = script.Parent -- ScreenGui "Executor"

local frame = gui:WaitForChild("Frame")
local codeBox = frame:WaitForChild("TextBox")
local execBtn = frame:WaitForChild("Execute")
local openBtn = gui:WaitForChild("Open")
local closeBtn = gui:WaitForChild("Close")

-- Output console (created at runtime, above the bottom command bar)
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
	local chunk, err = loadstring(code)
	if not chunk then
		output.Text = "Syntax error: " .. tostring(err)
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
		output.Visible = true
		print("[Executor] " .. output.Text)
		return
	end
	local ok, res = pcall(chunk)
	if ok then
		output.Text = tostring(res)
		output.TextColor3 = Color3.fromRGB(140, 220, 140)
	else
		output.Text = "Runtime error: " .. tostring(res)
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
	end
	output.Visible = true
	print("[Executor] " .. output.Text)
end

execBtn.MouseButton1Click:Connect(function()
	execute(codeBox.Text)
end)

-- Toggle: the visible button (text "C") collapses; the hidden one (text "O") expands.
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

return "ExecutorScript updated in StarterGui.Executor"
