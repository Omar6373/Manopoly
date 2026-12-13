extends Control

const GOLD := Color("#D8B66A")
const ORANGE := Color("#B96E3E")
const MUTED := Color("#A9A39A")
const SESSION_PATH := "user://guest_session.cfg"

var status_label: Label
var content: VBoxContainer
var guest_id := ""

func _ready() -> void:
	_build_screen()
	_restore_guest_session()

func _build_screen() -> void:
	set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	_layout_direction = Control.LAYOUT_DIRECTION_RTL

	var background := ColorRect.new()
	background.color = Color("#09090B")
	background.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	add_child(background)

	var glow := ColorRect.new()
	glow.color = Color(0.45, 0.29, 0.12, 0.10)
	glow.set_anchors_preset(Control.PRESET_TOP_WIDE)
	glow.custom_minimum_size.y = 300
	add_child(glow)

	var scroll := ScrollContainer.new()
	scroll.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	scroll.horizontal_scroll_mode = ScrollContainer.SCROLL_MODE_DISABLED
	add_child(scroll)

	var center := CenterContainer.new()
	center.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	center.size_flags_vertical = Control.SIZE_EXPAND_FILL
	scroll.add_child(center)

	content = VBoxContainer.new()
	content.custom_minimum_size = Vector2(560, 0)
	content.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	content.add_theme_constant_override("separation", 18)
	center.add_child(content)

	var spacer := Control.new()
	spacer.custom_minimum_size.y = 34
	content.add_child(spacer)

	var brand := Label.new()
	brand.text = "HM"
	brand.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	brand.add_theme_font_size_override("font_size", 76)
	brand.add_theme_color_override("font_color", GOLD)
	content.add_child(brand)

	var crown := Label.new()
	crown.text = "♛"
	crown.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	crown.add_theme_font_size_override("font_size", 46)
	crown.add_theme_color_override("font_color", GOLD)
	content.add_child(crown)

	var title := Label.new()
	title.text = "HALA MANOPLY"
	title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	title.add_theme_font_size_override("font_size", 29)
	title.add_theme_color_override("font_color", Color("#F4E8CE"))
	content.add_child(title)

	var studio := Label.new()
	studio.text = "ASHURIAN STUDIO"
	studio.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	studio.add_theme_font_size_override("font_size", 13)
	studio.add_theme_color_override("font_color", MUTED)
	content.add_child(studio)

	var gap := Control.new()
	gap.custom_minimum_size.y = 30
	content.add_child(gap)

	var heading := Label.new()
	heading.text = "مرحباً بك"
	heading.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	heading.add_theme_font_size_override("font_size", 27)
	heading.add_theme_color_override("font_color", GOLD)
	content.add_child(heading)

	var subtitle := Label.new()
	subtitle.text = "ادخل إلى عالم Hala Manoply"
	subtitle.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	subtitle.add_theme_font_size_override("font_size", 16)
	subtitle.add_theme_color_override("font_color", MUTED)
	content.add_child(subtitle)

	var email_input := _make_input("البريد الإلكتروني أو اسم المستخدم")
	content.add_child(email_input)
	var password_input := _make_input("كلمة المرور")
	password_input.secret = true
	content.add_child(password_input)

	var login_button := _make_button("تسجيل الدخول", GOLD, Color("#17130C"))
	login_button.pressed.connect(func() -> void:
		_show_status("تسجيل الدخول بالحساب يحتاج إلى ربط خدمة المصادقة.")
	)
	content.add_child(login_button)

	var register_button := _make_button("إنشاء حساب جديد", Color("#292522"), Color("#F1D9A5"))
	register_button.pressed.connect(func() -> void:
		_show_status("إنشاء الحساب يحتاج إلى ربط خدمة المصادقة.")
	)
	content.add_child(register_button)

	var divider := HSeparator.new()
	divider.add_theme_color_override("separator", Color("#51452F"))
	content.add_child(divider)

	var guest_button := _make_button("الدخول كضيف", ORANGE, Color.WHITE)
	guest_button.pressed.connect(_enter_as_guest)
	content.add_child(guest_button)

	status_label = _new_status_label()
	content.add_child(status_label)

	var foot := Label.new()
	foot.text = "يمكنك إنشاء حساب وربط تقدمك لاحقاً"
	foot.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	foot.add_theme_color_override("font_color", MUTED)
	foot.add_theme_font_size_override("font_size", 12)
	content.add_child(foot)

func _make_input(placeholder: String) -> LineEdit:
	var field := LineEdit.new()
	field.placeholder_text = placeholder
	field.custom_minimum_size.y = 58
	field.alignment = HORIZONTAL_ALIGNMENT_RIGHT
	field.add_theme_color_override("font_color", Color("#F5F0E7"))
	field.add_theme_color_override("font_placeholder_color", MUTED)
	field.add_theme_stylebox_override("normal", _panel_style(Color("#252321"), Color("#51452F")))
	field.add_theme_stylebox_override("focus", _panel_style(Color("#252321"), GOLD))
	return field

func _make_button(label: String, fill: Color, text_color: Color) -> Button:
	var button := Button.new()
	button.text = label
	button.custom_minimum_size.y = 62
	button.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	button.add_theme_font_size_override("font_size", 19)
	button.add_theme_color_override("font_color", text_color)
	button.add_theme_stylebox_override("normal", _panel_style(fill, fill))
	button.add_theme_stylebox_override("hover", _panel_style(fill.lightened(0.10), GOLD))
	button.add_theme_stylebox_override("pressed", _panel_style(fill.darkened(0.12), GOLD))
	return button

func _panel_style(fill: Color, border_color: Color) -> StyleBoxFlat:
	var style := StyleBoxFlat.new()
	style.bg_color = fill
	style.border_color = border_color
	style.set_border_width_all(1)
	style.set_corner_radius_all(14)
	style.content_margin_left = 18
	style.content_margin_right = 18
	style.content_margin_top = 10
	style.content_margin_bottom = 10
	return style

func _new_status_label() -> Label:
	var label := Label.new()
	label.text = ""
	label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	label.add_theme_color_override("font_color", GOLD)
	label.add_theme_font_size_override("font_size", 14)
	return label

func _enter_as_guest() -> void:
	var config := ConfigFile.new()
	if config.load(SESSION_PATH) == OK:
		guest_id = str(config.get_value("guest", "player_id", ""))
	if guest_id.is_empty():
		guest_id = "GUEST-" + str(randi_range(10000000, 99999999))
	config.set_value("guest", "player_id", guest_id)
	config.set_value("guest", "created_at", Time.get_datetime_string_from_system(true))
	config.set_value("guest", "is_guest", true)
	if config.save(SESSION_PATH) != OK:
		_show_status("تعذر حفظ جلسة الضيف على هذا الجهاز. حاول مرة أخرى.")
		return
	_show_guest_home()

func _restore_guest_session() -> void:
	var config := ConfigFile.new()
	if config.load(SESSION_PATH) == OK and bool(config.get_value("guest", "is_guest", false)):
		guest_id = str(config.get_value("guest", "player_id", ""))
		if not guest_id.is_empty():
			_show_guest_home()

func _show_guest_home() -> void:
	for child in content.get_children():
		child.queue_free()
	status_label = null

	var title := Label.new()
	title.text = "أهلاً بك في Hala Manoply"
	title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	title.add_theme_font_size_override("font_size", 26)
	title.add_theme_color_override("font_color", GOLD)
	content.add_child(title)

	var guest := Label.new()
	guest.text = "تم الدخول كضيف\nمعرّف اللاعب: " + guest_id
	guest.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	guest.add_theme_font_size_override("font_size", 18)
	guest.add_theme_color_override("font_color", Color("#F2E9D8"))
	content.add_child(guest)

	var note := Label.new()
	note.text = "هذه جلسة ضيف محفوظة على الجهاز. اربط حساباً لاحقاً للاحتفاظ بتقدمك عبر الأجهزة."
	note.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	note.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	note.add_theme_color_override("font_color", MUTED)
	content.add_child(note)

	status_label = _new_status_label()
	content.add_child(status_label)

	var continue_button := _make_button("متابعة", GOLD, Color("#17130C"))
	continue_button.pressed.connect(func() -> void:
		_show_status("تم تسجيل الدخول كضيف. الواجهة الرئيسية والألعاب ستُضاف في المراحل التالية.")
	)
	content.add_child(continue_button)

	var logout_button := _make_button("تسجيل الخروج", Color("#292522"), Color("#F1D9A5"))
	logout_button.pressed.connect(_logout_guest)
	content.add_child(logout_button)

func _logout_guest() -> void:
	var config := ConfigFile.new()
	config.load(SESSION_PATH)
	config.clear()
	config.save(SESSION_PATH)
	get_tree().reload_current_scene()

func _show_status(message: String) -> void:
	if is_instance_valid(status_label):
		status_label.text = message
