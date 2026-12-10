local f = loadstring
if f then
	local g, e = loadstring("return 42")
	if g then
		return "loadstring OK -> " .. tostring(g())
	else
		return "compile error: " .. tostring(e)
	end
else
	return "loadstring is nil"
end
