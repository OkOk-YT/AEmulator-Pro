-- Inject a server-side probe script to test runtime code-execution capabilities.
local sss = game:GetService("ServerScriptService")
local old = sss:FindFirstChild("ExecutorProbe")
if old then old:Destroy() end

local s = Instance.new("Script")
s.Name = "ExecutorProbe"
s.Parent = sss
s.Source = [[
local results = {}

results[1] = "loadstring type = " .. type(loadstring)

local ok2, res2 = pcall(function()
	local m = Instance.new("ModuleScript")
	m.Name = "ProbeModule"
	m.Source = "return 21 * 2"
	m.Parent = game:GetService("ServerScriptService")
	local v = require(m)
	m:Destroy()
	return v
end)
results[2] = ok2 and ("require-trick OK -> " .. tostring(res2)) or ("require-trick FAILED -> " .. tostring(res2))

local ok3, res3 = pcall(function()
	local m = Instance.new("ModuleScript")
	m.Source = "return 1"
	return "Source settable on runtime ModuleScript"
end)
results[3] = ok3 and ("runtime Source set OK -> " .. tostring(res3)) or ("runtime Source set FAILED -> " .. tostring(res3))

for _, r in ipairs(results) do
	print("[PROBE] " .. r)
	warn("[PROBE] " .. r)
end
]]

return "ExecutorProbe injected"
