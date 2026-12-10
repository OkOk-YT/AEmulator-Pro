-- Make the bottom-bar button icons scale proportionally with the buttons.
local gui = game.StarterGui:FindFirstChild("Serverside")
local main = gui and gui:FindFirstChild("Main")
local buttons = main and main:FindFirstChild("Inner") and main.Inner:FindFirstChild("ExecutorFrame") and main.Inner.ExecutorFrame:FindFirstChild("Buttons")
if not buttons then
	return "ERROR: Buttons not found"
end

local function fixIcon(btn)
	if not btn then return end
	local icon = btn:FindFirstChild("Icon")
	if not icon then return end

	-- Size by button height (scale), width driven by a 1:1 aspect constraint
	icon.Size = UDim2.new(0, 0, 0.5, 0)
	icon.Position = UDim2.new(0, 8, 0.5, 0)
	icon.AnchorPoint = Vector2.new(0, 0.5)

	local ar = icon:FindFirstChildOfClass("UIAspectRatioConstraint")
	if not ar then
		ar = Instance.new("UIAspectRatioConstraint")
		ar.Parent = icon
	end
	ar.AspectRatio = 1
	ar.DominantAxis = Enum.DominantAxis.Height
end

fixIcon(buttons:FindFirstChild("Execute"))
fixIcon(buttons:FindFirstChild("ToggleHide"))
fixIcon(buttons:FindFirstChild("Clear"))

return "Button icons now scale with button size"
