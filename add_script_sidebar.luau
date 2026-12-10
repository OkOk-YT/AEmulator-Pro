-- Populate the ScriptHub sidebar with the Roblox-Require-Scripts template (dark themed).
local gui = game.StarterGui:FindFirstChild("Serverside")
local main = gui and gui:FindFirstChild("Main")
local scripts = main and main:FindFirstChild("Inner") and main.Inner:FindFirstChild("ScriptHub") and main.Inner.ScriptHub:FindFirstChild("Scripts")
if not scripts then
	return "ERROR: ScriptHub/Scripts not found"
end

-- Restyle ScrollingFrame (dark + auto canvas + vertical list)
scripts.BackgroundColor3 = Color3.fromRGB(18, 18, 24)
scripts.BackgroundTransparency = 0
scripts.ScrollBarImageColor3 = Color3.fromRGB(88, 101, 242)
scripts.AutomaticCanvasSize = Enum.AutomaticSize.Y

local oldLayout = scripts:FindFirstChildOfClass("UIListLayout")
if oldLayout then oldLayout:Destroy() end
local layout = Instance.new("UIListLayout")
layout.FillDirection = Enum.FillDirection.Vertical
layout.HorizontalAlignment = Enum.HorizontalAlignment.Center
layout.Padding = UDim.new(0, 3)
layout.SortOrder = Enum.SortOrder.LayoutOrder
layout.Parent = scripts

-- Clear existing children (keep only the layout)
for _, c in ipairs(scripts:GetChildren()) do
	if c ~= layout then c:Destroy() end
end

local order = 0
local function addHeader(text)
	order = order + 1
	local h = Instance.new("TextLabel")
	h.Name = "Header_" .. text
	h.Size = UDim2.new(1, -16, 0, 28)
	h.BackgroundTransparency = 1
	h.TextColor3 = Color3.fromRGB(140, 155, 255)
	h.Font = Enum.Font.SourceSansBold
	h.TextSize = 15
	h.TextXAlignment = Enum.TextXAlignment.Left
	h.Text = text
	h.LayoutOrder = order
	h.Parent = scripts
end

local function addButton(name)
	order = order + 1
	local b = Instance.new("TextButton")
	b.Name = "Btn_" .. name
	b.Size = UDim2.new(1, -16, 0, 26)
	b.BackgroundColor3 = Color3.fromRGB(26, 26, 32)
	b.BackgroundTransparency = 0
	b.TextColor3 = Color3.fromRGB(215, 215, 222)
	b.Font = Enum.Font.Code
	b.TextSize = 13
	b.TextXAlignment = Enum.TextXAlignment.Left
	b.BorderSizePixel = 0
	b.Text = name
	b.LayoutOrder = order
	b:SetAttribute("script_name", name)
	b.Parent = scripts

	local corner = Instance.new("UICorner")
	corner.CornerRadius = UDim.new(0, 5)
	corner.Parent = b
end

local categories = {
	{ "Admin Scripts", { "Infinite Yield FE", "Old MrBean Admin" } },
	{ "Fun Scripts", {
		"Airstrike", "Armed Helicopter", "Barrel", "Chat Bypass", "Cigar",
		"Country Tracker", "Dark Lord", "Dex Explorer", "Excavator",
		"Grab Knife V4", "Gun Squad", "Hacker Message Popup", "Hamburger",
		"Infection V2", "Insert Tool", "Lua Hammer V2", "Memelord",
		"Minecraft Building", "Musketeer", "Neko Arc", "Polaris Cube",
		"Primadon", "R15 to R6 converter", "R6 Fighting Tool", "Remote C4",
		"Rusty Nail", "Sign Tool", "Silly Guitar", "Sledge Hammer",
		"TSB Gojo", "The Rock", "TopKEK v5", "TouHou Gun", "UNO",
		"the future", "you are an idiot",
	} },
	{ "Map Scripts", { "Gmod City", "ROBLOX HQ", "Space Elevator", "Walmart" } },
	{ "Server Destroyers", {
		"AI Special Ops", "Bot Control GUI", "Doge Army", "Mold Virus",
		"NOOT NOOT", "Nuclear Missile", "Obama Jumpscare", "c00lkidd gui",
	} },
}

for _, cat in ipairs(categories) do
	addHeader(cat[1])
	for _, name in ipairs(cat[2]) do
		addButton(name)
	end
end

return "ScriptHub sidebar populated (" .. order .. " items)"
