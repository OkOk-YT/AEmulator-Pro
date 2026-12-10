import json, io

# Edit 1: add search filtering inside the commandsFrame wiring block
old1 = (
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
    "end"
)

new1 = (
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
    "\tlocal searchBox = commandsFrame:FindFirstChild(\"SearchBox\")\n"
    "\tif searchBox then\n"
    "\t\tsearchBox:GetPropertyChangedSignal(\"Text\"):Connect(function()\n"
    "\t\t\tlocal q = searchBox.Text:lower()\n"
    "\t\t\tfor _, b in ipairs(commandsFrame:GetChildren()) do\n"
    "\t\t\t\tif b:IsA(\"TextButton\") then\n"
    "\t\t\t\t\tb.Visible = q == \"\" or b.Text:lower():find(q, 1, true) ~= nil\n"
    "\t\t\t\tend\n"
    "\t\t\tend\n"
    "\t\tend)\n"
    "\tend\n"
    "end"
)

# Edit 2: focus + clear search box when palette opens
old2 = (
    "\tif input.KeyCode == Enum.KeyCode.Quote then\n"
    "\t\tif commandsFrame then\n"
    "\t\t\tcommandsFrame.Visible = not commandsFrame.Visible\n"
    "\t\t\tif commandsFrame.Visible and suggestFrame then\n"
    "\t\t\t\tsuggestFrame.Visible = false\n"
    "\t\t\tend\n"
    "\t\tend\n"
    "\telseif input.KeyCode == Enum.KeyCode.Escape then"
)

new2 = (
    "\tif input.KeyCode == Enum.KeyCode.Quote then\n"
    "\t\tif commandsFrame then\n"
    "\t\t\tcommandsFrame.Visible = not commandsFrame.Visible\n"
    "\t\t\tif commandsFrame.Visible then\n"
    "\t\t\t\tif suggestFrame then\n"
    "\t\t\t\t\tsuggestFrame.Visible = false\n"
    "\t\t\t\tend\n"
    "\t\t\t\tlocal sb = commandsFrame:FindFirstChild(\"SearchBox\")\n"
    "\t\t\t\tif sb then\n"
    "\t\t\t\t\tsb.Text = \"\"\n"
    "\t\t\t\t\tsb:CaptureFocus()\n"
    "\t\t\t\tend\n"
    "\t\t\tend\n"
    "\t\tend\n"
    "\telseif input.KeyCode == Enum.KeyCode.Escape then"
)

args = {
    "file_path": "game.StarterGui.Executor.Script",
    "edits": [
        {"old_string": old1, "new_string": new1},
        {"old_string": old2, "new_string": new2},
    ],
    "datamodel_type": "Edit",
    "studio_id": "dc7d4f4f-7d1a-4c6e-b03c-5f80c8384400",
}

with io.open(r"C:/Users/omg/AppData/Local/Temp/search_edit.json", "w", encoding="utf-8") as f:
    json.dump(args, f, ensure_ascii=False)

print("generated search edit")
