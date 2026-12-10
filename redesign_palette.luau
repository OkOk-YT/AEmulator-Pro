-- Redesign the Commands palette: solid DARK theme + search box.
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
palette.BackgroundColor3 = Color3.fromRGB(15, 15, 19)
palette.BackgroundTransparency = 0
palette.BorderSizePixel = 1
palette.BorderColor3 = Color3.fromRGB(45, 45, 55)
palette.ZIndex = 10
palette.ClipsDescendants = true
palette.Visible = false
palette.Parent = gui

local corner = Instance.new("UICorner")
corner.CornerRadius = UDim.new(0, 10)
corner.Parent = palette

local layout = Instance.new("UIListLayout")
layout.FillDirection = Enum.FillDirection.Vertical
layout.HorizontalAlignment = Enum.HorizontalAlignment.Center
layout.Padding = UDim.new(0, 6)
layout.SortOrder = Enum.SortOrder.LayoutOrder
layout.Parent = palette

local search = Instance.new("TextBox")
search.Name = "SearchBox"
search.Size = UDim2.new(1, -20, 0, 34)
search.BackgroundColor3 = Color3.fromRGB(24, 24, 30)
search.BackgroundTransparency = 0
search.TextColor3 = Color3.fromRGB(230, 230, 235)
search.PlaceholderText = "Search commands..."
search.PlaceholderColor3 = Color3.fromRGB(130, 130, 140)
search.Font = Enum.Font.Code
search.TextSize = 14
search.ClearTextOnFocus = false
search.Text = ""
search.LayoutOrder = 0
search.Parent = palette

local searchCorner = Instance.new("UICorner")
searchCorner.CornerRadius = UDim.new(0, 6)
searchCorner.Parent = search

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
	b.Size = UDim2.new(1, -20, 0, 30)
	b.BackgroundColor3 = Color3.fromRGB(24, 24, 30)
	b.BackgroundTransparency = 0
	b.TextColor3 = Color3.fromRGB(220, 220, 225)
	b.Font = Enum.Font.Code
	b.TextSize = 14
	b.TextXAlignment = Enum.TextXAlignment.Left
	b.BorderSizePixel = 0
	b.Text = c.name .. "   " .. c.desc
	b.LayoutOrder = i
	b:SetAttribute("template", c.tpl)
	b.Parent = palette
end

return "Commands palette redesigned (dark + search)"
