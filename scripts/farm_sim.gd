extends RefCounted
class_name FarmSim

# Ported from the original Kotlin Sim.kt. Units and core formulas are retained.
const SEGS := 40
const FEED_PRICE_KG := 5.5
const FEED_TRUCK_KG := 10000.0

var start_hens := 1200
var rows := 4
var length := 40
var day := 1
var minutes := 480.0
var speed := 1
var paused := false
var alive := 1200.0
var health := 1.0
var lay_rate := 0.0
var out_temp := 18.0
var in_temp := 23.0
var auto_climate := true
var target_temp := 23.0
var manual_fan := 0.5
var fan := 0.4
var pad := false
var heat := 0.0
var ammonia := 8.0
var tank_cap := 600.0
var tank := 480.0
var water_auto := true
var valve := true
var pumping := false
var portion_row := 1200.0 / 4.0 * 0.115 / 3.0
var hopper_cap := portion_row * 1.25
var seg_kg := portion_row / float(SEGS)
var hopper := hopper_cap
var silo_cap := 40000.0
var silo := 20000.0
var carriage_state := 0 # 0 home, 1 outward, 2 end, 3 returning, 4 refill
var carriage_x := 0.0
var empty := false
var last_idx := 0
var trough: Array[float] = []
var feed_sat := 1.0
var water_sat := 1.0
var eggs := 0.0
var eggs_today := 0.0
var money := 50000.0

func _init():
	trough.resize(SEGS)
	trough.fill(0.0)

func hour() -> int: return int(minutes / 60.0)
func minute() -> int: return int(fmod(minutes, 60.0))
func mean_trough() -> float:
	var total := 0.0
	for v in trough: total += v
	return total / float(SEGS)
func egg_trays() -> int: return int(floor(eggs / 30.0))

func update(real_dt: float) -> void:
	if paused: return
	move_carriage(real_dt)
	step_world(real_dt * 6.0 * float(speed))

func step_world(dt_min: float) -> void:
	minutes += dt_min
	while minutes >= 1440.0:
		minutes -= 1440.0
		day += 1
		eggs_today = 0.0
	var hr := minutes / 60.0
	out_temp = 18.0 + 5.0 * sin(float(day) / 9.0) + 6.0 * sin(2.0 * PI * (hr - 9.0) / 24.0)
	heat = 0.0
	if auto_climate:
		pad = out_temp > target_temp
		var pad_cool := 4.0 if pad else 0.0
		fan = clamp(1.0 - (target_temp - (out_temp + 1.0) + pad_cool) / 9.0, 0.25, 1.0)
		var eq_no_heat := out_temp + 1.0 + 9.0 * (1.0 - fan) - pad_cool
		if eq_no_heat < target_temp: heat = min(target_temp - eq_no_heat, 6.0)
	else:
		fan = manual_fan
		pad = false
	var eq := out_temp + 1.0 + 9.0 * (1.0 - fan) - (4.0 if pad else 0.0) + heat
	in_temp += (eq - in_temp) * (1.0 - exp(-dt_min / 20.0))
	var amm_eq := 3.0 + 30.0 * pow(1.0 - fan, 2.0)
	ammonia += (amm_eq - ammonia) * (1.0 - exp(-dt_min / 90.0))
	var drinking := valve and tank > 0.0
	if drinking: tank -= alive * 0.25 / 1440.0 * dt_min
	if pad: tank -= float(start_hens) * 0.03 / 1440.0 * dt_min
	if water_auto:
		if tank < tank_cap * 0.35: pumping = true
		if tank > tank_cap * 0.95: pumping = false
	else: pumping = false
	if pumping: tank += tank_cap * 0.25 / 60.0 * dt_min
	tank = clamp(tank, 0.0, tank_cap)
	water_sat += ((1.0 if drinking else 0.0) - water_sat) * (1.0 - exp(-dt_min / 60.0))
	var dec := dt_min / 300.0
	for i in range(SEGS): trough[i] = maxf(0.0, trough[i] - dec) if trough[i] > 0.0 else 0.0
	feed_sat += ((1.0 if mean_trough() > 0.03 else 0.0) - feed_sat) * (1.0 - exp(-dt_min / 120.0))
	var t_score := maxf(0.0, absf(in_temp - 23.0) - 2.5)
	var f_t := clampf(1.0 - 0.06 * t_score, 0.2, 1.0)
	var f_a := clampf(1.0 - maxf(0.0, ammonia - 20.0) * 0.012, 0.3, 1.0)
	lay_rate = 0.93 * f_t * f_a * (0.3 + 0.7 * feed_sat) * (0.2 + 0.8 * water_sat) * (0.5 + 0.5 * health)
	var laid := alive * lay_rate / 1440.0 * dt_min
	eggs += laid
	eggs_today += laid
	var h_target := clampf(minf(1.0, minf(f_t / 0.85, minf(f_a / 0.9, minf(0.4 + 0.6 * feed_sat, 0.1 + 0.9 * water_sat)))), 0.0, 1.0)
	health += (h_target - health) * (1.0 - exp(-dt_min / 600.0))
	if health < 0.6: alive = maxf(0.0, alive - alive * (0.6 - health) * 0.02 / 1440.0 * dt_min)

func dispense(i: int) -> void:
	if empty: return
	var need := 1.0 - trough[i]
	var kg := need * seg_kg
	if hopper >= kg:
		hopper -= kg
		trough[i] = 1.0
	else:
		trough[i] = minf(1.0, trough[i] + hopper / seg_kg)
		hopper = 0.0
		empty = true
		carriage_state = 2

func move_carriage(dt: float) -> void:
	match carriage_state:
		1:
			carriage_x = minf(1.0, carriage_x + dt / 12.0)
			var idx := mini(SEGS - 1, int(carriage_x * SEGS))
			while last_idx <= idx and carriage_state == 1:
				dispense(last_idx)
				last_idx += 1
			if carriage_x >= 1.0 and carriage_state == 1: carriage_state = 2
		3:
			carriage_x = maxf(0.0, carriage_x - dt / 9.0)
			if carriage_x <= 0.0: carriage_state = 4 if hopper < hopper_cap * 0.98 else 0
		4:
			var want := minf(hopper_cap - hopper, hopper_cap / 6.0 * dt)
			var take := minf(want, silo / float(rows))
			hopper += take
			silo -= take * rows
			if hopper > 0.0: empty = false
			if take <= 0.0 or hopper >= hopper_cap - 0.01: carriage_state = 0

func start_feed() -> void:
	if carriage_state == 0 and hopper > 1.0:
		carriage_state = 1
		last_idx = 0
		empty = false
func return_home() -> void:
	if carriage_state == 1 or carriage_state == 2: carriage_state = 3
func can_buy_feed() -> bool: return money >= FEED_TRUCK_KG * FEED_PRICE_KG and silo + FEED_TRUCK_KG <= silo_cap
func buy_feed() -> void:
	if can_buy_feed():
		money -= FEED_TRUCK_KG * FEED_PRICE_KG
		silo += FEED_TRUCK_KG
func sell(price: float) -> int:
	var n := egg_trays()
	eggs -= float(n) * 30.0
	money += float(n) * price
	return n

func save_game() -> void:
	var c := ConfigFile.new()
	for key in ["day", "minutes", "alive", "health", "in_temp", "tank", "hopper", "silo", "eggs", "eggs_today", "money", "fan", "ammonia"]:
		c.set_value("farm", key, get(key))
	c.save("user://zuryat_save.cfg")
func load_game() -> void:
	var c := ConfigFile.new()
	if c.load("user://zuryat_save.cfg") != OK: return
	for key in ["day", "minutes", "alive", "health", "in_temp", "tank", "hopper", "silo", "eggs", "eggs_today", "money", "fan", "ammonia"]:
		if c.has_section_key("farm", key): set(key, c.get_value("farm", key))
