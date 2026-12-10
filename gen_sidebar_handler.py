import json, io

code = (
    "local gui = script:FindFirstAncestorOfClass(\"ScreenGui\")\n"
    "local source\n"
    "if gui then\n"
    "\tfor _, d in ipairs(gui:GetDescendants()) do\n"
    "\t\tif d:IsA(\"TextBox\") and d.Name == \"Source\" then\n"
    "\t\t\tsource = d\n"
    "\t\t\tbreak\n"
    "\t\tend\n"
    "\tend\n"
    "end\n"
    "\n"
    "for _, b in ipairs(script.Parent:GetChildren()) do\n"
    "\tif b:IsA(\"TextButton\") then\n"
    "\t\tb.MouseButton1Click:Connect(function()\n"
    "\t\t\tlocal name = b:GetAttribute(\"script_name\")\n"
    "\t\t\tif name and source then\n"
    "\t\t\t\tsource.Text = \"-- \" .. name\n"
    "\t\t\tend\n"
    "\t\tend)\n"
    "\tend\n"
    "end\n"
)

args = {
    "file_path": "game.StarterGui.Serverside.Main.Inner.ScriptHub.ScriptHubHandler",
    "className": "LocalScript",
    "edits": [{"old_string": "", "new_string": code}],
    "datamodel_type": "Edit",
    "studio_id": "dc7d4f4f-7d1a-4c6e-b03c-5f80c8384400",
}

with io.open(r"C:/Users/omg/AppData/Local/Temp/sidebar_handler.json", "w", encoding="utf-8") as f:
    json.dump(args, f, ensure_ascii=False)

print("generated sidebar handler")
