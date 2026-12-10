-- Add an icon to the ToggleHide ("Hide Source") button.
local gui = game.StarterGui:FindFirstChild("Serverside")
local main = gui and gui:FindFirstChild("Main")
local inner = main and main:FindFirstChild("Inner")
local execFrame = inner and inner:FindFirstChild("ExecutorFrame")
local buttons = execFrame and execFrame:FindFirstChild("Buttons")
local hide = buttons and buttons:FindFirstChild("ToggleHide")

if not hide then
	return "ERROR: ToggleHide button not found"
end

local old = hide:FindFirstChild("Icon")
if old then old:Destroy() end

local icon = Instance.new("ImageLabel")
icon.Name = "Icon"
icon.Image = "rbxassetid://77021826549143"
icon.Size = UDim2.new(0, 18, 0, 18)
icon.Position = UDim2.new(0, 10, 0.5, 0)
icon.AnchorPoint = Vector2.new(0, 0.5)
icon.BackgroundTransparency = 1
icon.ScaleType = Enum.ScaleType.Fit
icon.ZIndex = 2
icon.Parent = hide

return "Hide button icon added (rbxassetid://77021826549143)"
