local gui = game.StarterGui:FindFirstChild("Executor")
if gui then
	gui.Enabled = true
	return "Executor UI shown (Enabled = true)"
end
return "Executor not found"
