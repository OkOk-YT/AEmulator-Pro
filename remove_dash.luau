local gui = game.StarterGui:FindFirstChild("Executor")
local palette = gui and gui:FindFirstChild("Commands")
local count = 0
if palette then
	for _, b in ipairs(palette:GetChildren()) do
		if b:IsA("TextButton") then
			b.Text = string.gsub(b.Text, "  —  ", "  ")
			count = count + 1
		end
	end
end
return "dash removed from " .. count .. " buttons"
