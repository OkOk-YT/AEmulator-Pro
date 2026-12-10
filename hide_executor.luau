local gui = game.StarterGui:FindFirstChild("Executor")
if gui then
	gui.Enabled = false
	return "Executor UI hidden (Enabled = false)"
end
return "Executor not found"
