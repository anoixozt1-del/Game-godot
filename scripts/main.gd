extends Node3D

const SIM_SCRIPT = preload("res://scripts/farm_sim.gd")
var sim
var world_root: Node3D
var camera: Camera3D
var sun: DirectionalLight3D
var carriage: Node3D
var chickens: Array[Node3D] = []
var egg_nodes: Array[MeshInstance3D] = []
var hud: CanvasLayer
var status_label: Label
var detail_label: Label
var notice_label: Label
var camera_yaw := -0.62
var camera_pitch := -0.36
var camera_distance := 19.0
var dragging := false
var last_mouse := Vector2.ZERO
var elapsed := 0.0
var night_mix := 0.0

func _ready() -> void:
	sim = SIM_SCRIPT.new()
	sim.load_game()
	_build_environment()
	_build_farm()
	_build_camera()
	_build_hud()
	_update_camera()

func _process(delta: float) -> void:
	elapsed += delta
	sim.update(delta)
	_update_carriage()
	_update_chickens(delta)
	_update_daylight(delta)
	_update_hud()
	if int(elapsed) % 12 == 0 and fmod(elapsed, 1.0) < delta: sim.save_game()

func _input(event: InputEvent) -> void:
	if event is InputEventMouseButton:
		if event.button_index == MOUSE_BUTTON_RIGHT or event.button_index == MOUSE_BUTTON_MIDDLE:
			dragging = event.pressed
			last_mouse = event.position
		elif event.button_index == MOUSE_BUTTON_WHEEL_UP and event.pressed:
			camera_distance = maxf(9.0, camera_distance - 1.2); _update_camera()
		elif event.button_index == MOUSE_BUTTON_WHEEL_DOWN and event.pressed:
			camera_distance = minf(30.0, camera_distance + 1.2); _update_camera()
	elif event is InputEventMouseMotion and dragging:
		var d: Vector2 = event.position - last_mouse
		camera_yaw -= d.x * 0.006
		camera_pitch = clamp(camera_pitch - d.y * 0.004, -0.9, -0.12)
		last_mouse = event.position
		_update_camera()
	elif event is InputEventScreenTouch:
		if event.pressed: last_mouse = event.position
	elif event is InputEventScreenDrag:
		camera_yaw -= event.relative.x * 0.004
		camera_pitch = clamp(camera_pitch - event.relative.y * 0.003, -0.9, -0.12)
		_update_camera()

func _mat(color: Color, rough := 0.85, metal := 0.0) -> StandardMaterial3D:
	var m := StandardMaterial3D.new(); m.albedo_color = color; m.roughness = rough; m.metallic = metal
	return m

func _mesh_box(parent: Node3D, size: Vector3, pos: Vector3, material: Material, name := "Box") -> MeshInstance3D:
	var n := MeshInstance3D.new(); n.name = name
	var mesh := BoxMesh.new(); mesh.size = size; n.mesh = mesh; n.position = pos; n.material_override = material; parent.add_child(n)
	return n

func _mesh_cylinder(parent: Node3D, radius: float, height: float, pos: Vector3, material: Material, name := "Cylinder") -> MeshInstance3D:
	var n := MeshInstance3D.new(); n.name = name
	var mesh := CylinderMesh.new(); mesh.top_radius = radius; mesh.bottom_radius = radius; mesh.height = height; n.mesh = mesh; n.position = pos; n.material_override = material; parent.add_child(n)
	return n

func _build_environment() -> void:
	var env := WorldEnvironment.new(); var e := Environment.new()
	e.background_mode = Environment.BG_SKY
	var sky := Sky.new(); var sky_mat := ProceduralSkyMaterial.new()
	sky_mat.sky_top_color = Color("31516d"); sky_mat.sky_horizon_color = Color("e8b982")
	sky_mat.ground_bottom_color = Color("263c32"); sky_mat.ground_horizon_color = Color("9d9a77")
	sky.sky_material = sky_mat; e.sky = sky
	e.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR; e.ambient_light_color = Color("b8c5c6"); e.ambient_light_energy = 0.65
	e.tonemap_mode = Environment.TONE_MAPPER_FILMIC; e.tonemap_exposure = 1.0
	env.environment = e; add_child(env)
	sun = DirectionalLight3D.new(); sun.rotation_degrees = Vector3(-48, -32, 0); sun.light_energy = 1.35; sun.shadow_enabled = true; sun.directional_shadow_max_distance = 45; add_child(sun)
	world_root = Node3D.new(); world_root.name = "FarmWorld"; add_child(world_root)
	var ground := _mesh_box(world_root, Vector3(90, 0.3, 90), Vector3(0, -0.25, 0), _mat(Color("526b3e")), "Ground")
	# subtle farm plots and perimeter
	for i in range(9):
		_mesh_box(world_root, Vector3(0.035, 0.015, 60), Vector3(-28 + i * 7, -0.08, 0), _mat(Color("657c48")), "FieldRow")
	for x in [-15.0, 15.0]:
		for z in [-12.0, 12.0]:
			var trunk := _mesh_cylinder(world_root, 0.22, 2.2, Vector3(x, 1.0, z), _mat(Color("59432e")), "TreeTrunk")
			var crown := MeshInstance3D.new(); var s := SphereMesh.new(); s.radius = 1.45; s.height = 2.8; crown.mesh = s; crown.position = Vector3(x, 2.8, z); crown.material_override = _mat(Color("36583b")); world_root.add_child(crown)

func _build_farm() -> void:
	var barn := Node3D.new(); barn.name = "PoultryHouse"; world_root.add_child(barn)
	_mesh_box(barn, Vector3(15, 5.5, 9), Vector3(0, 2.75, 0), _mat(Color("c7bca1")), "InsulatedWall")
	_mesh_box(barn, Vector3(15.6, 0.35, 9.6), Vector3(0, 5.55, 0), _mat(Color("303c42")), "Roof")
	_mesh_box(barn, Vector3(15.2, 0.18, 0.16), Vector3(0, 3.1, 4.58), _mat(Color("4b5553")), "FrontBeam")
	# four-tier cage bank, repeated along the long axis
	var cage_root := Node3D.new(); cage_root.name = "FourTierCages"; barn.add_child(cage_root)
	for row in range(4):
		var z := -3.1 + row * 2.05
		_mesh_box(cage_root, Vector3(13.2, 0.12, 1.35), Vector3(0, 0.65, z), _mat(Color("777f7e"), 1.0, 0.55), "CageFloor")
		for tier in range(4):
			var y := 1.0 + tier * 1.05
			_mesh_box(cage_root, Vector3(13.2, 0.045, 0.045), Vector3(0, y, z - 0.68), _mat(Color("aab2ae"), 0.4, 0.7), "WireFront")
			_mesh_box(cage_root, Vector3(13.2, 0.045, 0.045), Vector3(0, y, z + 0.68), _mat(Color("aab2ae"), 0.4, 0.7), "WireBack")
			for xx in range(14):
				_mesh_box(cage_root, Vector3(0.035, 0.92, 0.035), Vector3(-6.3 + xx * 0.97, y + 0.46, z - 0.68), _mat(Color("aab2ae"), 0.45, 0.65), "WireVertical")
	# feeder rails and feed carriage
	_mesh_box(barn, Vector3(13.8, 0.12, 0.12), Vector3(0, 5.0, 4.0), _mat(Color("687579"), 0.35, 0.65), "FeederRail")
	carriage = Node3D.new(); carriage.name = "FeedCarriage"; barn.add_child(carriage)
	_mesh_box(carriage, Vector3(0.8, 0.6, 0.7), Vector3(0, 4.55, 4.0), _mat(Color("d6a64c"), 0.48, 0.25), "HopperBody")
	_mesh_cylinder(carriage, 0.17, 0.12, Vector3(-0.25, 4.2, 3.72), _mat(Color("202a2d"), 0.4, 0.3), "WheelA")
	_mesh_cylinder(carriage, 0.17, 0.12, Vector3(0.25, 4.2, 3.72), _mat(Color("202a2d"), 0.4, 0.3), "WheelB")
	# water line and drinking nipples
	_mesh_box(barn, Vector3(13.2, 0.07, 0.07), Vector3(0, 2.2, 3.55), _mat(Color("7aa7b2"), 0.25, 0.45), "WaterPipe")
	for i in range(27): _mesh_cylinder(barn, 0.035, 0.22, Vector3(-6.2 + i * 0.47, 2.02, 3.55), _mat(Color("aab9ba"), 0.3, 0.6), "Nipple")
	# egg collection conveyor outside the house
	_mesh_box(world_root, Vector3(12, 0.25, 1.15), Vector3(0, 0.8, 6.2), _mat(Color("343b3c"), 0.55, 0.2), "EggConveyor")
	_mesh_box(world_root, Vector3(12, 0.07, 0.9), Vector3(0, 0.96, 6.2), _mat(Color("a7a18d", 0.75)), "Belt")
	for i in range(20):
		var egg := MeshInstance3D.new(); var em := SphereMesh.new(); em.radius = 0.13; em.height = 0.19; egg.mesh = em; egg.scale = Vector3(0.78, 1.0, 0.78); egg.position = Vector3(-5.4 + i * 0.55, 1.12, 6.2); egg.material_override = _mat(Color("f0e5c9"), 0.28); world_root.add_child(egg); egg_nodes.append(egg)
	# silos and water tank
	for x in [-9.0, 9.0]:
		_mesh_cylinder(world_root, 1.0, 4.3, Vector3(x, 2.15, -7.0), _mat(Color("9da6a5"), 0.42, 0.55), "FeedSilo")
		var cap := MeshInstance3D.new(); var cm := SphereMesh.new(); cm.radius = 1.0; cm.height = 1.0; cap.mesh = cm; cap.scale = Vector3(1, 0.5, 1); cap.position = Vector3(x, 4.25, -7); cap.material_override = _mat(Color("69787a"), 0.38, 0.5); world_root.add_child(cap)
	_mesh_cylinder(world_root, 0.85, 2.8, Vector3(10, 1.4, 4.0), _mat(Color("648d9a"), 0.35, 0.35), "WaterTank")
	# chickens: procedural low-poly models, animated individually
	for i in range(42):
		var chicken := _make_chicken()
		var x := -6.0 + float(i % 14) * 0.9
		var z := -2.7 + float(int(i / 14)) * 1.8
		chicken.position = Vector3(x, 1.2 + float(i % 4) * 1.05, z)
		barn.add_child(chicken); chickens.append(chicken)
	# environment props
	_mesh_box(world_root, Vector3(2.8, 0.12, 1.8), Vector3(-12, 0.1, 7), _mat(Color("6b523a")), "Pallet")
	_mesh_box(world_root, Vector3(1.0, 0.7, 0.8), Vector3(-12, 0.5, 7), _mat(Color("b99a61")), "FeedCrate")

func _make_chicken() -> Node3D:
	var root := Node3D.new(); root.name = "Chicken"
	var body := MeshInstance3D.new(); var bm := SphereMesh.new(); bm.radius = 0.34; bm.height = 0.62; body.mesh = bm; body.scale = Vector3(1.0, 0.83, 1.28); body.position.y = 0.34; body.material_override = _mat(Color("eee9d9"), 0.92); root.add_child(body)
	var head := MeshInstance3D.new(); var hm := SphereMesh.new(); hm.radius = 0.19; hm.height = 0.36; head.mesh = hm; head.position = Vector3(0, 0.68, -0.32); head.material_override = _mat(Color("f2eddf")); root.add_child(head)
	var beak := MeshInstance3D.new(); var bmsh := PrismMesh.new(); bmsh.size = Vector3(0.14, 0.12, 0.2); beak.mesh = bmsh; beak.position = Vector3(0, 0.63, -0.53); beak.material_override = _mat(Color("d99a37")); root.add_child(beak)
	var comb := _mesh_box(root, Vector3(0.12, 0.18, 0.08), Vector3(0, 0.86, -0.3), _mat(Color("b94d42")), "Comb")
	for side in [-1.0, 1.0]:
		var eye := MeshInstance3D.new(); var em := SphereMesh.new(); em.radius = 0.035; eye.mesh = em; eye.position = Vector3(side * 0.14, 0.72, -0.46); eye.material_override = _mat(Color("171717")); root.add_child(eye)
		_mesh_box(root, Vector3(0.07, 0.28, 0.07), Vector3(side * 0.12, 0.12, 0.02), _mat(Color("d39a43")), "Leg")
	return root

func _build_camera() -> void:
	camera = Camera3D.new(); camera.name = "FarmCamera"; camera.fov = 48; camera.current = true; add_child(camera)

func _update_camera() -> void:
	var target := Vector3(0, 2.1, 1.0)
	var offset := Vector3(sin(camera_yaw) * cos(camera_pitch), -sin(camera_pitch), cos(camera_yaw) * cos(camera_pitch)) * camera_distance
	camera.position = target + offset
	camera.look_at(target, Vector3.UP)

func _update_carriage() -> void:
	if carriage == null: return
	carriage.position.x = -6.5 + sim.carriage_x * 13.0
	carriage.visible = sim.carriage_state != 0 or sim.hopper > 0.0

func _update_chickens(delta: float) -> void:
	for i in range(chickens.size()):
		var c := chickens[i]
		c.position.y += sin(elapsed * 3.0 + float(i)) * 0.0015
		c.rotation.y = sin(elapsed * 0.55 + float(i) * 2.1) * 0.08

func _update_daylight(delta: float) -> void:
	var hour := float(sim.hour()) + float(sim.minute()) / 60.0
	var target_night := 1.0 if hour < 6.0 or hour > 19.0 else (0.35 if hour < 8.0 or hour > 17.0 else 0.0)
	night_mix = move_toward(night_mix, target_night, delta * 0.06)
	sun.light_energy = lerpf(1.35, 0.22, night_mix)
	sun.rotation_degrees.x = lerpf(-48.0, -12.0, night_mix)

func _build_hud() -> void:
	hud = CanvasLayer.new(); add_child(hud)
	var top := PanelContainer.new(); top.position = Vector2(18, 16); top.size = Vector2(620, 86); hud.add_child(top)
	var top_style := StyleBoxFlat.new(); top_style.bg_color = Color(0.055, 0.09, 0.085, 0.88); top_style.corner_radius_top_left = 18; top_style.corner_radius_top_right = 18; top_style.corner_radius_bottom_left = 18; top_style.corner_radius_bottom_right = 18; top.add_theme_stylebox_override("panel", top_style)
	var v := VBoxContainer.new(); top.add_child(v)
	var title := Label.new(); title.text = "ZÜRÝAT  •  CHICKEN FARM"; title.add_theme_font_size_override("font_size", 19); title.add_theme_color_override("font_color", Color("f4e8c8")); v.add_child(title)
	status_label = Label.new(); status_label.add_theme_font_size_override("font_size", 15); status_label.add_theme_color_override("font_color", Color("e0e8d8")); v.add_child(status_label)
	var panel := PanelContainer.new(); panel.position = Vector2(18, 118); panel.size = Vector2(270, 224); hud.add_child(panel)
	var pstyle := StyleBoxFlat.new(); pstyle.bg_color = Color(0.055, 0.09, 0.085, 0.86); pstyle.corner_radius_top_left = 16; pstyle.corner_radius_top_right = 16; pstyle.corner_radius_bottom_left = 16; pstyle.corner_radius_bottom_right = 16; panel.add_theme_stylebox_override("panel", pstyle)
	var pv := VBoxContainer.new(); panel.add_child(pv)
	var h := Label.new(); h.text = "FERMA DOLANDYRYŞY"; h.add_theme_color_override("font_color", Color("f4e8c8")); h.add_theme_font_size_override("font_size", 16); pv.add_child(h)
	_add_button(pv, "Iým paýlaýjyny işlet", _on_feed)
	_add_button(pv, "Ýumurtgalary sat", _on_sell)
	_add_button(pv, "10 tonna iým satyn al", _on_buy_feed)
	_add_button(pv, "Iým maşynyny yzyna al", _on_return)
	_add_button(pv, "Pauza / dowam", _on_pause)
	_add_button(pv, "Ýatda sakla", _on_save)
	var right := PanelContainer.new(); right.anchor_left = 1.0; right.anchor_right = 1.0; right.offset_left = -300; right.offset_right = -18; right.offset_top = 16; right.offset_bottom = 156; hud.add_child(right)
	var rs := StyleBoxFlat.new(); rs.bg_color = Color(0.055, 0.09, 0.085, 0.86); rs.corner_radius_top_left = 16; rs.corner_radius_top_right = 16; rs.corner_radius_bottom_left = 16; rs.corner_radius_bottom_right = 16; right.add_theme_stylebox_override("panel", rs)
	detail_label = Label.new(); detail_label.add_theme_font_size_override("font_size", 15); detail_label.add_theme_color_override("font_color", Color("e7eadc")); right.add_child(detail_label)
	var hint := Label.new(); hint.text = "Kamerany aýlamak: sag düwme / süýşürmek   •   Ýakynlaşdyrmak: teker"; hint.position = Vector2(18, 860); hint.add_theme_color_override("font_color", Color("f4e8c8")); hint.add_theme_font_size_override("font_size", 13); hud.add_child(hint)
	notice_label = Label.new(); notice_label.position = Vector2(650, 820); notice_label.size = Vector2(500, 35); notice_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER; notice_label.add_theme_color_override("font_color", Color("fff0c8")); hud.add_child(notice_label)

func _add_button(parent: VBoxContainer, text_value: String, callback: Callable) -> void:
	var b := Button.new(); b.text = text_value; b.custom_minimum_size = Vector2(240, 27); b.add_theme_font_size_override("font_size", 14); b.pressed.connect(callback); parent.add_child(b)

func _update_hud() -> void:
	status_label.text = "Gün %d  •  %02d:%02d     Towuk: %d     Pul: %s TMT" % [sim.day, sim.hour(), sim.minute(), int(sim.alive), _money_text(sim.money)]
	detail_label.text = "ÝUMURTGA: %d\nŞu gün: %d\n30-luk gap: %d\nIçki temperatura: %.1f°C\nDaşky temperatura: %.1f°C\nÇyglylyk / howa: %.0f%% fan\nSuw: %.0f / %.0f L\nIým bunkeri: %.1f kg\nSilo: %.0f kg\nTowuk saglygy: %.0f%%" % [int(sim.eggs), int(sim.eggs_today), sim.egg_trays(), sim.in_temp, sim.out_temp, sim.fan * 100.0, sim.tank, sim.tank_cap, sim.hopper, sim.silo, sim.health * 100.0]

func _money_text(value: float) -> String:
	return "%.0f" % value
func _notify(message: String) -> void:
	notice_label.text = message
	await get_tree().create_timer(2.5).timeout
	if notice_label.text == message: notice_label.text = ""
func _on_feed() -> void:
	sim.start_feed(); _notify("Iým paýlaýjy işe başlady")
func _on_sell() -> void:
	var count: int = sim.sell(90.0); _notify("%d gap ýumurtga satyldy" % count if count > 0 else "Satmak üçin 30 ýumurtga gerek")
func _on_buy_feed() -> void:
	if sim.can_buy_feed():
		sim.buy_feed(); _notify("Silo iým bilen dolduryldy")
	else:
		_notify("Pul ýa-da silo sygymy ýeterlik däl")
func _on_return() -> void:
	sim.return_home(); _notify("Iým paýlaýjy yzyna gaýdýar")
func _on_pause() -> void:
	sim.paused = not sim.paused; _notify("Oýun duruzyldy" if sim.paused else "Oýun dowam edýär")
func _on_save() -> void:
	sim.save_game(); _notify("Oýun ýatda saklandy")
