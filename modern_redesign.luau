-- Modern dark redesign for the "Serverside" executor UI (color restyle + rounded buttons).
local gui = game.StarterGui:FindFirstChild("Serverside")
local main = gui and gui:FindFirstChild("Main")
if not main then
	return "ERROR: Serverside/Main not found"
end

local function setBg(obj, r, g, b, transparency)
	if not obj then return end
	obj.BackgroundColor3 = Color3.fromRGB(r, g, b)
	if transparency ~= nil then obj.BackgroundTransparency = transparency end
end

local function setText(obj, r, g, b)
	if not obj then return end
	obj.TextColor3 = Color3.fromRGB(r, g, b)
end

local function addCorner(obj, radius)
	if not obj then return end
	if not obj:FindFirstChild("UICorner") then
		local c = Instance.new("UICorner")
		c.CornerRadius = UDim.new(0, radius)
		c.Parent = obj
	end
end

-- Window
setBg(main, 20, 20, 26, 0)

-- Borders
local borders = main:FindFirstChild("Borders")
if borders then
	for _, b in ipairs(borders:GetChildren()) do
		if b:IsA("Frame") then setBg(b, 42, 42, 54, 0) end
	end
end

-- Title bar
local top = main:FindFirstChild("Top")
setBg(top, 28, 28, 36, 0)

-- Content area
local inner = main:FindFirstChild("Inner")
setBg(inner, 18, 18, 24, 0)

-- Sidebar
local sidebar = inner and inner:FindFirstChild("Sidebar")
setBg(sidebar, 24, 24, 32, 0)
if sidebar then
	setText(sidebar:FindFirstChild("SName"), 150, 160, 200)
	local exec = sidebar:FindFirstChild("Executor")
	if exec then setBg(exec, 88, 101, 242, 0); setText(exec, 255, 255, 255) end
	local shub = sidebar:FindFirstChild("SHub")
	if shub then setBg(shub, 30, 30, 40, 0); setText(shub, 205, 205, 215) end
	local credits = sidebar:FindFirstChild("Credits")
	if credits then setBg(credits, 30, 30, 40, 0); setText(credits, 205, 205, 215) end
end

-- Executor view
local execFrame = inner and inner:FindFirstChild("ExecutorFrame")
setBg(execFrame, 18, 18, 24, 0)

local execInner = execFrame and execFrame:FindFirstChild("Inner")
setBg(execInner, 12, 12, 17, 0)

-- Editor (source text box)
local srcScroll = execInner and execInner:FindFirstChild("SrcScroll")
local src = srcScroll and srcScroll:FindFirstChild("Source")
setBg(src, 12, 12, 17, 0)
setText(src, 232, 232, 238)

-- Line-number gutter
local lines = execInner and execInner:FindFirstChild("Lines")
setBg(lines, 15, 15, 21, 0)
if lines then setText(lines:FindFirstChild("LinesAmt"), 120, 120, 132) end

-- Buttons
local buttons = execFrame and execFrame:FindFirstChild("Buttons")
if buttons then
	local exe = buttons:FindFirstChild("Execute")
	setBg(exe, 88, 101, 242, 0); setText(exe, 255, 255, 255); addCorner(exe, 8)
	local clear = buttons:FindFirstChild("Clear")
	setBg(clear, 229, 72, 77, 0); setText(clear, 255, 255, 255); addCorner(clear, 8)
	local hide = buttons:FindFirstChild("ToggleHide")
	setBg(hide, 44, 44, 54, 0); setText(hide, 210, 210, 220); addCorner(hide, 8)
end

-- ScriptHub + Credits (dark)
local sh = inner and inner:FindFirstChild("ScriptHub")
setBg(sh, 18, 18, 24, 0)
if sh then setText(sh:FindFirstChild("Title"), 220, 220, 228) end

local credits = inner and inner:FindFirstChild("Credits")
setBg(credits, 18, 18, 24, 0)

return "modern dark redesign applied"
