package com.ojasos.app.`data`.local.db

import androidx.room.RoomDatabaseConstructor

public actual object OjasOsDatabaseConstructor : RoomDatabaseConstructor<OjasOsDatabase> {
  actual override fun initialize(): OjasOsDatabase =
      com.ojasos.app.`data`.local.db.OjasOsDatabase_Impl()
}
