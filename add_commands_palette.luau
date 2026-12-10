-- Add a "Commands" palette (menu) to the Executor GUI. Opened with the ' key.
local gui = game.StarterGui:FindFirstChild("Executor")
if not gui then
	return "ERROR: Executor not found"
end

local old = gui:FindFirstChild("Commands")
if old then old:Destroy() end

local palette = Instance.new("Frame")
palette.Name = "Commands"
palette.Position = UDim2.new(0.27, 0, 0.22, 0)
palette.Size = UDim2.new(0.46, 0, 0.5, 0)
palette.BackgroundColor3 = Color3.fromRGB(12, 12, 16)
palette.BackgroundTransparency = 0.12
palette.BorderSizePixel = 0
palette.ZIndex = 10
palette.ClipsDescendants = true
palette.Visible = false
palette.Parent = gui

local corner = Instance.new("UICorner")
corner.CornerRadius = UDim.new(0, 10)
corner.Parent = palette

local layout = Instance.new("UIListLayout")
layout.FillDirection = Enum.FillDirection.Vertical
layout.Padding = UDim.new(0, 3)
layout.SortOrder = Enum.SortOrder.LayoutOrder
layout.Parent = palette

local title = Instance.new("TextLabel")
title.Name = "Title"
title.Size = UDim2.new(1, -20, 0, 30)
title.Position = UDim2.new(0, 10, 0, 6)
title.BackgroundTransparency = 1
title.Font = Enum.Font.SourceSansBold
title.TextSize = 18
title.TextColor3 = Color3.fromRGB(255, 255, 255)
title.TextXAlignment = Enum.TextXAlignment.Left
title.Text = "Commands  (press ' to toggle)"
title.LayoutOrder = 0
title.Parent = palette

local commands = {
	{ name = "help", desc = "List all commands", tpl = "help" },
	{ name = "print", desc = "Print a message", tpl = "print " },
	{ name = "warn", desc = "Warn a message", tpl = "warn " },
	{ name = "walkspeed", desc = "Set WalkSpeed", tpl = "walkspeed " },
	{ name = "jumppower", desc = "Set JumpPower", tpl = "jumppower " },
	{ name = "teleport", desc = "Teleport by offset", tpl = "teleport 0 50 0" },
	{ name = "destroy", desc = "Destroy a part by name", tpl = "destroy " },
	{ name = "respawn", desc = "Respawn character", tpl = "respawn" },
	{ name = "wait", desc = "Wait N seconds", tpl = "wait 1" },
}

for i, c in ipairs(commands) do
	local b = Instance.new("TextButton")
	b.Name = "Cmd" .. i
	b.Size = UDim2.new(1, -20, 0, 28)
	b.BackgroundColor3 = Color3.fromRGB(30, 30, 36)
	b.BackgroundTransparency = 0.2
	b.TextColor3 = Color3.fromRGB(230, 230, 230)
	b.Font = Enum.Font.Code
	b.TextSize = 14
	b.TextXAlignment = Enum.TextXAlignment.Left
	b.BorderSizePixel = 0
	b.Text = c.name .. "  —  " .. c.desc
	b.LayoutOrder = i
	b:SetAttribute("template", c.tpl)
	b.Parent = palette
end

return "Commands palette added"
