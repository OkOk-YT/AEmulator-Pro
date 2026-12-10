-- Add a "Clear" button to the bottom bar (shrink TextBox to make room).
local gui = game.StarterGui:FindFirstChild("Executor")
local frame = gui and gui:FindFirstChild("Frame")
if not frame then
	return "ERROR: Frame not found"
end

local tb = frame:FindFirstChild("TextBox")
if tb then
	tb.Size = UDim2.new(0.798, 0, tb.Size.Y.Scale, tb.Size.Y.Offset)
end

local old = frame:FindFirstChild("Clear")
if old then old:Destroy() end

local btn = Instance.new("TextButton")
btn.Name = "Clear"
btn.Size = UDim2.new(0.058, 0, 1.0, 0)
btn.Position = UDim2.new(0.805, 0, 0, 0)
btn.BackgroundColor3 = Color3.fromRGB(150, 40, 40)
btn.BackgroundTransparency = 0.2
btn.TextColor3 = Color3.fromRGB(255, 255, 255)
btn.Font = Enum.Font.SourceSansBold
btn.TextScaled = true
btn.TextSize = 14
btn.Text = "Clear"
btn.Parent = frame

return "Clear button added to Frame"
