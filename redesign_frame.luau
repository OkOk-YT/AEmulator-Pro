-- Modern redesign of the main executor window (Frame) into a dark code editor.
local gui = game.StarterGui:FindFirstChild("Executor")
local frame = gui and gui:FindFirstChild("Frame")
if not frame then
	return "ERROR: Frame not found"
end

-- Clear old children (keep it simple: rebuild)
for _, c in ipairs(frame:GetChildren()) do
	c:Destroy()
end

-- Window
frame.Position = UDim2.new(0.19, 0, 0.15, 0)
frame.Size = UDim2.new(0.62, 0, 0.52, 0)
frame.BackgroundColor3 = Color3.fromRGB(20, 20, 26)
frame.BackgroundTransparency = 0
frame.BorderSizePixel = 1
frame.BorderColor3 = Color3.fromRGB(45, 45, 55)
frame.ClipsDescendants = true

local fcorner = Instance.new("UICorner")
fcorner.CornerRadius = UDim.new(0, 10)
fcorner.Parent = frame

-- Title bar
local titleBar = Instance.new("Frame")
titleBar.Name = "TitleBar"
titleBar.Size = UDim2.new(1, 0, 0, 38)
titleBar.Position = UDim2.new(0, 0, 0, 0)
titleBar.BackgroundColor3 = Color3.fromRGB(28, 28, 35)
titleBar.BackgroundTransparency = 0
titleBar.BorderSizePixel = 0
titleBar.Parent = frame

local tcorner = Instance.new("UICorner")
tcorner.CornerRadius = UDim.new(0, 10)
tcorner.Parent = titleBar

local title = Instance.new("TextLabel")
title.Name = "Title"
title.Size = UDim2.new(1, -100, 1, 0)
title.Position = UDim2.new(0, 14, 0, 0)
title.BackgroundTransparency = 1
title.Font = Enum.Font.SourceSansBold
title.TextSize = 16
title.TextColor3 = Color3.fromRGB(235, 235, 240)
title.TextXAlignment = Enum.TextXAlignment.Left
title.Text = "Executor"
title.Parent = titleBar

local closeBtn = Instance.new("TextButton")
closeBtn.Name = "Close"
closeBtn.Size = UDim2.new(0, 32, 0, 28)
closeBtn.Position = UDim2.new(1, -40, 0, 5)
closeBtn.BackgroundColor3 = Color3.fromRGB(200, 55, 55)
closeBtn.BackgroundTransparency = 0
closeBtn.TextColor3 = Color3.fromRGB(255, 255, 255)
closeBtn.Font = Enum.Font.SourceSansBold
closeBtn.TextSize = 14
closeBtn.Text = "X"
closeBtn.Parent = titleBar

local ccorner = Instance.new("UICorner")
ccorner.CornerRadius = UDim.new(0, 6)
ccorner.Parent = closeBtn

-- Line number gutter
local lineNumbers = Instance.new("TextLabel")
lineNumbers.Name = "LineNumbers"
lineNumbers.Position = UDim2.new(0, 8, 0, 44)
lineNumbers.Size = UDim2.new(0, 34, 1, -88)
lineNumbers.BackgroundTransparency = 1
lineNumbers.TextColor3 = Color3.fromRGB(130, 130, 140)
lineNumbers.Font = Enum.Font.Code
lineNumbers.TextSize = 14
lineNumbers.TextXAlignment = Enum.TextXAlignment.Right
lineNumbers.TextYAlignment = Enum.TextYAlignment.Top
lineNumbers.Text = "1"
lineNumbers.Parent = frame

-- Code editor
local codeBox = Instance.new("TextBox")
codeBox.Name = "TextBox"
codeBox.Position = UDim2.new(0, 46, 0, 44)
codeBox.Size = UDim2.new(1, -54, 1, -88)
codeBox.BackgroundColor3 = Color3.fromRGB(16, 16, 20)
codeBox.BackgroundTransparency = 0
codeBox.TextColor3 = Color3.fromRGB(225, 225, 230)
codeBox.PlaceholderText = "print('hello world')"
codeBox.PlaceholderColor3 = Color3.fromRGB(120, 120, 130)
codeBox.Font = Enum.Font.Code
codeBox.TextSize = 14
codeBox.TextXAlignment = Enum.TextXAlignment.Left
codeBox.TextYAlignment = Enum.TextYAlignment.Top
codeBox.ClearTextOnFocus = false
codeBox.MultiLine = true
codeBox.Text = ""
codeBox.Parent = frame

local boxCorner = Instance.new("UICorner")
boxCorner.CornerRadius = UDim.new(0, 6)
boxCorner.Parent = codeBox

-- Toolbar
local function addToolButton(name, text, posX, w, bg)
	local b = Instance.new("TextButton")
	b.Name = name
	b.Size = UDim2.new(0, w, 0, 30)
	b.Position = UDim2.new(0, posX, 1, -36)
	b.BackgroundColor3 = bg
	b.BackgroundTransparency = 0
	b.TextColor3 = Color3.fromRGB(255, 255, 255)
	b.Font = Enum.Font.SourceSansBold
	b.TextSize = 14
	b.Text = text
	b.Parent = frame
	local c = Instance.new("UICorner")
	c.CornerRadius = UDim.new(0, 6)
	c.Parent = b
	return b
end

addToolButton("Execute", "Execute", 10, 96, Color3.fromRGB(46, 160, 90))
addToolButton("Clear", "Clear", 112, 72, Color3.fromRGB(180, 60, 60))
addToolButton("Hide", "Hide", 190, 72, Color3.fromRGB(62, 62, 72))
addToolButton("R6", "R6", 268, 48, Color3.fromRGB(45, 45, 55))
addToolButton("R15", "R15", 322, 48, Color3.fromRGB(45, 45, 55))

return "Frame redesigned into modern code editor"
