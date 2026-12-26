package dev.obscuria.loot_journal.fragmentum.api.config

interface Configurable<T> {

	val name: String
	val default: T

	fun get(): T

	fun set(value: T)

	fun save()
}
