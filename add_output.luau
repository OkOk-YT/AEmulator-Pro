-- Add a persistent "Output" element to the existing Executor GUI, and
-- point the existing LocalScript at it (no runtime UI creation).
local gui = game.StarterGui:FindFirstChild("Executor")
if not gui then
	return "ERROR: 'Executor' ScreenGui not found"
end

-- Clean up probe leftover
local probe = game:GetService("ServerScriptService"):FindFirstChild("ExecutorProbe")
if probe then probe:Destroy() end

-- Ensure Output element exists in the tree
local output = gui:FindFirstChild("Output")
if not output then
	output = Instance.new("TextLabel")
	output.Name = "Output"
	output.Parent = gui
end
output.Size = UDim2.new(0.994, 0, 0.12, 0)
output.Position = UDim2.new(0.003, 0, 0.81, 0)
output.BackgroundColor3 = Color3.fromRGB(16, 16, 18)
output.BackgroundTransparency = 0.15
output.TextColor3 = Color3.fromRGB(200, 220, 200)
output.Font = Enum.Font.Code
output.TextSize = 14
output.TextXAlignment = Enum.TextXAlignment.Left
output.TextYAlignment = Enum.TextYAlignment.Top
output.TextWrapped = true
output.Text = "Output"
output.Visible = true

-- Update the LocalScript to use the persistent Output element
local clientScript = gui:FindFirstChild("ExecutorScript")
if clientScript then
	clientScript.Source = [[
local gui = script.Parent
local frame = gui:WaitForChild("Frame")
local codeBox = frame:WaitForChild("TextBox")
local execBtn = frame:WaitForChild("Execute")
local openBtn = gui:WaitForChild("Open")
local closeBtn = gui:WaitForChild("Close")
local output = gui:WaitForChild("Output")

local remote = game:GetService("ReplicatedStorage"):WaitForChild("ExecuteRemote")

local function execute(code)
	local okInvoke, out = pcall(function()
		return remote:InvokeServer(code)
	end)
	if not okInvoke then
		output.Text = "Invoke error: " .. tostring(out)
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
		output.Visible = true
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

return "Output element added to StarterGui.Executor; ExecutorScript updated to use it"
