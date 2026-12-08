package com.example.caixadafeirinha.domain.repository

interface ImageStorage {
    suspend fun saveFromUri(uri: String): String?
    suspend fun delete(path: String)
}