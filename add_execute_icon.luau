-- Add an icon to the Execute button.
local gui = game.StarterGui:FindFirstChild("Serverside")
local main = gui and gui:FindFirstChild("Main")
local inner = main and main:FindFirstChild("Inner")
local execFrame = inner and inner:FindFirstChild("ExecutorFrame")
local buttons = execFrame and execFrame:FindFirstChild("Buttons")
local execute = buttons and buttons:FindFirstChild("Execute")

if not execute then
	return "ERROR: Execute button not found"
end

local old = execute:FindFirstChild("Icon")
if old then old:Destroy() end

local icon = Instance.new("ImageLabel")
icon.Name = "Icon"
icon.Image = "rbxassetid://116651535114885"
icon.Size = UDim2.new(0, 18, 0, 18)
icon.Position = UDim2.new(0, 10, 0.5, 0)
icon.AnchorPoint = Vector2.new(0, 0.5)
icon.BackgroundTransparency = 1
icon.ScaleType = Enum.ScaleType.Fit
icon.ZIndex = 2
icon.Parent = execute

return "Execute icon added (rbxassetid://116651535114885)"
