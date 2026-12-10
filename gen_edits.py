import json, io

STUDIO = "dc7d4f4f-7d1a-4c6e-b03c-5f80c8384400"

# ---- Client snippet edits (8) ----
client_edits = [
    ("print('hello world')", "print hello world"),
    ("warn('something went wrong')", "warn something went wrong"),
    ("game.Players.LocalPlayer.Character.Humanoid.WalkSpeed = 100", "walkspeed 100"),
    ("game.Players.LocalPlayer.Character.Humanoid.UseJumpPower = true; game.Players.LocalPlayer.Character.Humanoid.JumpPower = 150", "jumppower 150"),
    ("game.Players.LocalPlayer.Character.HumanoidRootPart.CFrame += Vector3.new(0, 50, 0)", "teleport 0 50 0"),
    ("workspace.Part:Destroy()", "destroy Part"),
    ("game.Players.LocalPlayer:LoadCharacter()", "respawn"),
    ("task.wait(1)", "wait 1"),
]
client_edits_payload = [
    {"old_string": o, "new_string": n} for (o, n) in client_edits
]

client_args = {
    "file_path": "game.StarterGui.Executor.Script",
    "edits": client_edits_payload,
    "datamodel_type": "Edit",
    "studio_id": STUDIO,
}

# ---- Server edit (replace loadstring OnServerInvoke) ----
server_old = (
    "remote.OnServerInvoke = function(player, code)\n"
    "\tif type(code) ~= \"string\" then\n"
    "\t\treturn { ok = false, result = \"Error: code must be a string\" }\n"
    "\tend\n"
    "\tif type(loadstring) ~= \"function\" then\n"
    "\t\tlocal hint = enabledOk\n"
    "\t\t\tand \"loadstring is disabled on this server.\"\n"
    "\t\t\tor \"loadstring could not be enabled (LoadStringEnabled property unavailable).\"\n"
    "\t\treturn { ok = false, result = \"Error: \" .. hint .. \" Enable 'Load String Enabled' on ServerScriptService in Studio's Properties panel, then restart the playtest.\" }\n"
    "\tend\n"
    "\tlocal chunk, err = loadstring(code)\n"
    "\tif not chunk then\n"
    "\t\treturn { ok = false, result = \"Syntax error: \" .. tostring(err) }\n"
    "\tend\n"
    "\tlocal ok, res = pcall(chunk)\n"
    "\tif ok then\n"
    "\t\treturn { ok = true, result = tostring(res) }\n"
    "\telse\n"
    "\t\treturn { ok = false, result = \"Runtime error: \" .. tostring(res) }\n"
    "\tend\n"
    "end"
)

server_new = (
    "local function helpText()\n"
    "\treturn \"Commands: print <text> | warn <text> | walkspeed <n> | jumppower <n> | teleport <x> <y> <z> | destroy <name> | respawn | wait <n> | help\"\n"
    "end\n"
    "\n"
    "local function parse(input)\n"
    "\tlocal parts = {}\n"
    "\tfor w in string.gmatch(input, \"%S+\") do\n"
    "\t\ttable.insert(parts, w)\n"
    "\tend\n"
    "\treturn parts\n"
    "end\n"
    "\n"
    "remote.OnServerInvoke = function(player, code)\n"
    "\tlocal parts = parse(type(code) == \"string\" and code or \"\")\n"
    "\tlocal cmd = (parts[1] or \"\"):lower()\n"
    "\n"
    "\tif cmd == \"help\" or cmd == \"\" then\n"
    "\t\treturn { ok = true, result = helpText() }\n"
    "\telseif cmd == \"print\" then\n"
    "\t\tlocal msg = table.concat(parts, \" \", 2)\n"
    "\t\tprint(msg)\n"
    "\t\treturn { ok = true, result = msg ~= \"\" and msg or \"(empty)\" }\n"
    "\telseif cmd == \"warn\" then\n"
    "\t\tlocal msg = table.concat(parts, \" \", 2)\n"
    "\t\twarn(msg)\n"
    "\t\treturn { ok = true, result = msg ~= \"\" and msg or \"(empty)\" }\n"
    "\telseif cmd == \"walkspeed\" then\n"
    "\t\tlocal n = tonumber(parts[2])\n"
    "\t\tlocal hum = player.Character and player.Character:FindFirstChildOfClass(\"Humanoid\")\n"
    "\t\tif n and hum then\n"
    "\t\t\thum.WalkSpeed = n\n"
    "\t\t\treturn { ok = true, result = \"WalkSpeed set to \" .. n }\n"
    "\t\tend\n"
    "\t\treturn { ok = false, result = \"Usage: walkspeed <number>\" }\n"
    "\telseif cmd == \"jumppower\" then\n"
    "\t\tlocal n = tonumber(parts[2])\n"
    "\t\tlocal hum = player.Character and player.Character:FindFirstChildOfClass(\"Humanoid\")\n"
    "\t\tif n and hum then\n"
    "\t\t\thum.UseJumpPower = true\n"
    "\t\t\thum.JumpPower = n\n"
    "\t\t\treturn { ok = true, result = \"JumpPower set to \" .. n }\n"
    "\t\tend\n"
    "\t\treturn { ok = false, result = \"Usage: jumppower <number>\" }\n"
    "\telseif cmd == \"teleport\" then\n"
    "\t\tlocal x, y, z = tonumber(parts[2]), tonumber(parts[3]), tonumber(parts[4])\n"
    "\t\tlocal hrp = player.Character and player.Character:FindFirstChild(\"HumanoidRootPart\")\n"
    "\t\tif x and y and z and hrp then\n"
    "\t\t\thrp.CFrame = hrp.CFrame + Vector3.new(x, y, z)\n"
    "\t\t\treturn { ok = true, result = \"Teleported by \" .. x .. \",\" .. y .. \",\" .. z }\n"
    "\t\tend\n"
    "\t\treturn { ok = false, result = \"Usage: teleport <x> <y> <z>\" }\n"
    "\telseif cmd == \"destroy\" then\n"
    "\t\tlocal name = parts[2]\n"
    "\t\tlocal obj = name and workspace:FindFirstChild(name)\n"
    "\t\tif obj then\n"
    "\t\t\tobj:Destroy()\n"
    "\t\t\treturn { ok = true, result = \"Destroyed \" .. name }\n"
    "\t\tend\n"
    "\t\treturn { ok = false, result = \"Not found: \" .. tostring(name) }\n"
    "\telseif cmd == \"respawn\" then\n"
    "\t\tplayer:LoadCharacter()\n"
    "\t\treturn { ok = true, result = \"Respawned \" .. player.Name }\n"
    "\telseif cmd == \"wait\" then\n"
    "\t\tlocal n = tonumber(parts[2]) or 1\n"
    "\t\ttask.wait(n)\n"
    "\t\treturn { ok = true, result = \"Waited \" .. n .. \"s\" }\n"
    "\tend\n"
    "\n"
    "\treturn { ok = false, result = \"Unknown command. \" .. helpText() }\n"
    "end"
)

server_args = {
    "file_path": "game.ServerScriptService.Server",
    "edits": [{"old_string": server_old, "new_string": server_new}],
    "datamodel_type": "Edit",
    "studio_id": STUDIO,
}

with io.open(r"C:/Users/omg/AppData/Local/Temp/client_edit.json", "w", encoding="utf-8") as f:
    json.dump(client_args, f, ensure_ascii=False)
with io.open(r"C:/Users/omg/AppData/Local/Temp/server_edit.json", "w", encoding="utf-8") as f:
    json.dump(server_args, f, ensure_ascii=False)

print("generated client_edits:", len(client_edits_payload), "server_edit: 1")
