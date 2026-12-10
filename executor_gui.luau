-- Executor GUI builder (runs in Studio Edit mode via execute_luau)
-- Creates a ScreenGui + LocalScript in StarterGui.
local StarterGui = game:GetService("StarterGui")

local existing = StarterGui:FindFirstChild("ExecutorGUI")
if existing then
	existing:Destroy()
end

local gui = Instance.new("ScreenGui")
gui.Name = "ExecutorGUI"
gui.ResetOnSpawn = false
gui.ZIndexBehavior = Enum.ZIndexBehavior.Sibling
gui.Parent = StarterGui

local frame = Instance.new("Frame")
frame.Name = "Main"
frame.Size = UDim2.new(0, 380, 0, 340)
frame.Position = UDim2.new(0, 20, 0, 80)
frame.BackgroundColor3 = Color3.fromRGB(22, 22, 24)
frame.BorderSizePixel = 0
frame.Parent = gui

local corner = Instance.new("UICorner")
corner.CornerRadius = UDim.new(0, 8)
corner.Parent = frame

local title = Instance.new("TextLabel")
title.Size = UDim2.new(1, -24, 0, 30)
title.Position = UDim2.new(0, 12, 0, 8)
title.BackgroundTransparency = 1
title.Font = Enum.Font.SourceSansBold
title.TextSize = 16
title.TextColor3 = Color3.fromRGB(255, 255, 255)
title.TextXAlignment = Enum.TextXAlignment.Left
title.Text = "Executor"
title.Parent = frame

local codeBox = Instance.new("TextBox")
codeBox.Name = "CodeInput"
codeBox.Size = UDim2.new(1, -24, 1, -150)
codeBox.Position = UDim2.new(0, 12, 0, 46)
codeBox.BackgroundColor3 = Color3.fromRGB(40, 40, 44)
codeBox.TextColor3 = Color3.fromRGB(225, 225, 225)
codeBox.Font = Enum.Font.Code
codeBox.TextSize = 14
codeBox.TextXAlignment = Enum.TextXAlignment.Left
codeBox.TextYAlignment = Enum.TextYAlignment.Top
codeBox.ClearTextOnFocus = false
codeBox.MultiLine = true
codeBox.PlaceholderText = "-- paste Luau code here"
codeBox.PlaceholderColor3 = Color3.fromRGB(120, 120, 120)
codeBox.Parent = frame

local codeCorner = Instance.new("UICorner")
codeCorner.CornerRadius = UDim.new(0, 4)
codeCorner.Parent = codeBox

local execBtn = Instance.new("TextButton")
execBtn.Name = "Execute"
execBtn.Size = UDim2.new(0, 120, 0, 34)
execBtn.Position = UDim2.new(0, 12, 1, -46)
execBtn.BackgroundColor3 = Color3.fromRGB(46, 180, 90)
execBtn.TextColor3 = Color3.fromRGB(255, 255, 255)
execBtn.Font = Enum.Font.SourceSansBold
execBtn.TextSize = 15
execBtn.Text = "Execute"
execBtn.Parent = frame

local execCorner = Instance.new("UICorner")
execCorner.CornerRadius = UDim.new(0, 4)
execCorner.Parent = execBtn

local clearBtn = Instance.new("TextButton")
clearBtn.Name = "Clear"
clearBtn.Size = UDim2.new(0, 80, 0, 34)
clearBtn.Position = UDim2.new(0, 140, 1, -46)
clearBtn.BackgroundColor3 = Color3.fromRGB(200, 70, 70)
clearBtn.TextColor3 = Color3.fromRGB(255, 255, 255)
clearBtn.Font = Enum.Font.SourceSansBold
clearBtn.TextSize = 15
clearBtn.Text = "Clear"
clearBtn.Parent = frame

local clearCorner = Instance.new("UICorner")
clearCorner.CornerRadius = UDim.new(0, 4)
clearCorner.Parent = clearBtn

local output = Instance.new("TextLabel")
output.Name = "Output"
output.Size = UDim2.new(1, -24, 0, 36)
output.Position = UDim2.new(0, 12, 1, -92)
output.BackgroundColor3 = Color3.fromRGB(16, 16, 18)
output.TextColor3 = Color3.fromRGB(200, 200, 200)
output.Font = Enum.Font.Code
output.TextSize = 13
output.TextXAlignment = Enum.TextXAlignment.Left
output.TextWrapped = true
output.Text = "Output"
output.Parent = frame

local outCorner = Instance.new("UICorner")
outCorner.CornerRadius = UDim.new(0, 4)
outCorner.Parent = output

local handler = Instance.new("LocalScript")
handler.Name = "ExecutorHandler"
handler.Parent = gui

handler.Source = [[
local gui = script.Parent
local main = gui.Main
local codeBox = main.CodeInput
local execBtn = main.Execute
local clearBtn = main.Clear
local output = main.Output

local function execute(code)
	local chunk, err = loadstring(code)
	if not chunk then
		output.Text = "Syntax error: " .. tostring(err)
		output.TextColor3 = Color3.fromRGB(255, 120, 120)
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
end

execBtn.MouseButton1Click:Connect(function()
	execute(codeBox.Text)
end)

clearBtn.MouseButton1Click:Connect(function()
	codeBox.Text = ""
	output.Text = "Output"
	output.TextColor3 = Color3.fromRGB(200, 200, 200)
end)
]]
