import json, io

old = (
    "\t\t\tb.MouseButton1Click:Connect(function()\n"
    "\t\t\t\tlocal tpl = b:GetAttribute(\"template\")\n"
    "\t\t\t\tif tpl then\n"
    "\t\t\t\t\tcodeBox.Text = tpl\n"
    "\t\t\t\t\tcodeBox:CaptureFocus()\n"
    "\t\t\t\t\tcodeBox.CursorPosition = #tpl + 1\n"
    "\t\t\t\tend\n"
    "\t\t\t\tcommandsFrame.Visible = false\n"
    "\t\t\tend)"
)

new = (
    "\t\t\tb.MouseButton1Click:Connect(function()\n"
    "\t\t\t\tlocal action = b:GetAttribute(\"action\")\n"
    "\t\t\t\tif action == \"rig\" then\n"
    "\t\t\t\t\tlocal val = b:GetAttribute(\"value\")\n"
    "\t\t\t\t\tif rigRemote and val then\n"
    "\t\t\t\t\t\tlocal okInvoke, out = pcall(function()\n"
    "\t\t\t\t\t\t\treturn rigRemote:InvokeServer(val)\n"
    "\t\t\t\t\t\tend)\n"
    "\t\t\t\t\t\tif okInvoke and out and out.ok then\n"
    "\t\t\t\t\t\t\toutput.Text = out.result\n"
    "\t\t\t\t\t\t\toutput.TextColor3 = Color3.fromRGB(140, 220, 140)\n"
    "\t\t\t\t\t\telse\n"
    "\t\t\t\t\t\t\toutput.Text = out and out.result or \"Rig switch failed\"\n"
    "\t\t\t\t\t\t\toutput.TextColor3 = Color3.fromRGB(255, 120, 120)\n"
    "\t\t\t\t\t\tend\n"
    "\t\t\t\t\t\toutput.Visible = true\n"
    "\t\t\t\t\tend\n"
    "\t\t\t\t\tcommandsFrame.Visible = false\n"
    "\t\t\t\telse\n"
    "\t\t\t\t\tlocal tpl = b:GetAttribute(\"template\")\n"
    "\t\t\t\t\tif tpl then\n"
    "\t\t\t\t\t\tcodeBox.Text = tpl\n"
    "\t\t\t\t\t\tcodeBox:CaptureFocus()\n"
    "\t\t\t\t\t\tcodeBox.CursorPosition = #tpl + 1\n"
    "\t\t\t\t\tend\n"
    "\t\t\t\t\tcommandsFrame.Visible = false\n"
    "\t\t\t\tend\n"
    "\t\t\tend)"
)

args = {
    "file_path": "game.StarterGui.Executor.Script",
    "edits": [{"old_string": old, "new_string": new}],
    "datamodel_type": "Edit",
    "studio_id": "dc7d4f4f-7d1a-4c6e-b03c-5f80c8384400",
}

with io.open(r"C:/Users/omg/AppData/Local/Temp/rig_wiring.json", "w", encoding="utf-8") as f:
    json.dump(args, f, ensure_ascii=False)

print("generated rig wiring")
