import json, io

# Exact block currently present: execBtn handler + clearBtn handler
old = (
    "execBtn.MouseButton1Click:Connect(function()\n"
    "\texecute(codeBox.Text)\n"
    "end)\n"
    "\n"
    "local clearBtn = frame:FindFirstChild(\"Clear\")\n"
    "if clearBtn then\n"
    "\tclearBtn.MouseButton1Click:Connect(function()\n"
    "\t\tcodeBox.Text = \"\"\n"
    "\t\tif output then\n"
    "\t\t\toutput.Text = \"Output\"\n"
    "\t\t\toutput.Visible = false\n"
    "\t\tend\n"
    "\tend)\n"
    "end"
)

appended = (
    "\n\n"
    "local commandsFrame = gui:FindFirstChild(\"Commands\")\n"
    "local UIS = game:GetService(\"UserInputService\")\n"
    "\n"
    "if commandsFrame then\n"
    "\tfor _, b in ipairs(commandsFrame:GetChildren()) do\n"
    "\t\tif b:IsA(\"TextButton\") then\n"
    "\t\t\tb.MouseButton1Click:Connect(function()\n"
    "\t\t\t\tlocal tpl = b:GetAttribute(\"template\")\n"
    "\t\t\t\tif tpl then\n"
    "\t\t\t\t\tcodeBox.Text = tpl\n"
    "\t\t\t\t\tcodeBox:CaptureFocus()\n"
    "\t\t\t\t\tcodeBox.CursorPosition = #tpl + 1\n"
    "\t\t\t\tend\n"
    "\t\t\t\tcommandsFrame.Visible = false\n"
    "\t\t\tend)\n"
    "\t\tend\n"
    "\tend\n"
    "end\n"
    "\n"
    "UIS.InputBegan:Connect(function(input, gameProcessed)\n"
    "\tif gameProcessed then\n"
    "\t\treturn\n"
    "\tend\n"
    "\tif input.KeyCode == Enum.KeyCode.Quote then\n"
    "\t\tif commandsFrame then\n"
    "\t\t\tcommandsFrame.Visible = not commandsFrame.Visible\n"
    "\t\t\tif commandsFrame.Visible and suggestFrame then\n"
    "\t\t\t\tsuggestFrame.Visible = false\n"
    "\t\t\tend\n"
    "\t\tend\n"
    "\telseif input.KeyCode == Enum.KeyCode.Escape then\n"
    "\t\tif commandsFrame then\n"
    "\t\t\tcommandsFrame.Visible = false\n"
    "\t\tend\n"
    "\tend\n"
    "end)"
)

new = old + appended

args = {
    "file_path": "game.StarterGui.Executor.Script",
    "edits": [{"old_string": old, "new_string": new}],
    "datamodel_type": "Edit",
    "studio_id": "dc7d4f4f-7d1a-4c6e-b03c-5f80c8384400",
}

with io.open(r"C:/Users/omg/AppData/Local/Temp/palette_edit.json", "w", encoding="utf-8") as f:
    json.dump(args, f, ensure_ascii=False)

print("generated palette edit")
