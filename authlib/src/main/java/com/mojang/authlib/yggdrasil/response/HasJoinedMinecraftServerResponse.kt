package com.mojang.authlib.yggdrasil.response

import java.util.UUID
import com.mojang.authlib.properties.PropertyMap

data class HasJoinedMinecraftServerResponse(
    val id: UUID,
    val properties: PropertyMap
) : Response()
