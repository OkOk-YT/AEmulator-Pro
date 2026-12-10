-- Hide the Executor UI in Edit viewport; show it only during Play mode.
local starterGui = game:GetService("StarterGui")
local gui = starterGui:FindFirstChild("Executor")
if not gui then
	return "ERROR: Executor not found"
end

-- 1) Hidden in Edit viewport
gui.Enabled = false

-- 2) Boot script (sibling, runs on client during Play) re-enables it
local bootName = "ExecutorBoot"
local old = starterGui:FindFirstChild(bootName)
if old then old:Destroy() end

local boot = Instance.new("LocalScript")
boot.Name = bootName
boot.Parent = starterGui
boot.Source = [[
local gui = script.Parent:WaitForChild("Executor")
gui.Enabled = true
]]

return "Executor hidden in Edit; will show only in Play (ExecutorBoot)"
