@tool
class_name Profile
extends Control

@export var character_name := "":
	set(value):
		character_name = value
		_render()

@export var tagline := "":
	set(value):
		tagline = value
		_render()

@export var avatar_texture: Texture2D = null:
	set(value):
		avatar_texture = value
		_render()

@export_multiline() var quote := "":
	set(value):
		quote = value
		_render()

@onready var name_label: Label = %Name
@onready var tagline_label: Label = %Tagline
@onready var avatar_image: TextureRect = %AvatarImage
@onready var quote_label: Label = %Quote


func _ready() -> void:
	_render()


func _render() -> void:
	if not is_node_ready(): return
	name_label.text = character_name
	tagline_label.text = tagline
	avatar_image.texture = avatar_texture
	quote_label.text = '"%s"' % quote
