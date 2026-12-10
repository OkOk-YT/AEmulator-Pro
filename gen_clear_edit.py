import json, io

old = (
    "execBtn.MouseButton1Click:Connect(function()\n"
    "\texecute(codeBox.Text)\n"
    "end)"
)

new = (
    old
    + "\n\n"
    + "local clearBtn = frame:FindFirstChild(\"Clear\")\n"
    + "if clearBtn then\n"
    + "\tclearBtn.MouseButton1Click:Connect(function()\n"
    + "\t\tcodeBox.Text = \"\"\n"
    + "\t\tif output then\n"
    + "\t\t\toutput.Text = \"Output\"\n"
    + "\t\t\toutput.Visible = false\n"
    + "\t\tend\n"
    + "\tend)\n"
    + "end"
)

args = {
    "file_path": "game.StarterGui.Executor.Script",
    "edits": [{"old_string": old, "new_string": new}],
    "datamodel_type": "Edit",
    "studio_id": "dc7d4f4f-7d1a-4c6e-b03c-5f80c8384400",
}

with io.open(r"C:/Users/omg/AppData/Local/Temp/clear_edit.json", "w", encoding="utf-8") as f:
    json.dump(args, f, ensure_ascii=False)

print("generated clear edit")
