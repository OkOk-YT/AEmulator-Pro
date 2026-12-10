-- Replace the 9 command buttons in the Commands palette with R6 / R15 buttons.
local gui = game.StarterGui:FindFirstChild("Executor")
local palette = gui and gui:FindFirstChild("Commands")
if not palette then
	return "ERROR: Commands palette not found"
end

-- Remove existing command buttons
for _, b in ipairs(palette:GetChildren()) do
	if b:IsA("TextButton") then
		b:Destroy()
	end
end

-- Add R6 / R15 rig buttons
local items = {
	{ name = "Cmd1", label = "R6", value = "R6" },
	{ name = "Cmd2", label = "R15", value = "R15" },
}

for i, it in ipairs(items) do
	local b = Instance.new("TextButton")
	b.Name = it.name
	b.Size = UDim2.new(1, -20, 0, 34)
	b.BackgroundColor3 = Color3.fromRGB(24, 24, 30)
	b.BackgroundTransparency = 0
	b.TextColor3 = Color3.fromRGB(220, 220, 225)
	b.Font = Enum.Font.Code
	b.TextSize = 15
	b.TextXAlignment = Enum.TextXAlignment.Left
	b.BorderSizePixel = 0
	b.Text = it.label
	b.LayoutOrder = i
	b:SetAttribute("action", "rig")
	b:SetAttribute("value", it.value)
	b.Parent = palette
end

return "Commands palette now has R6 / R15"
