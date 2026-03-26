package com.biblioteca.manager;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoDBManager {

    private static final String CONNECTION_STRING = "mongodb+srv://pablohego2002_db_user:461812Ph@biblioteca.8nse4xo.mongodb.net/?appName=biblioteca";
    private static final String DATABASE_NAME = "biblioteca";

    private static MongoDBManager instancia;
    private MongoClient mongoClient;
    private MongoDatabase database;

    // Constructor 
    private MongoDBManager() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            System.out.println("✅ Conexión a MongoDB Atlas establecida.");
        } catch (Exception e) {
            throw new RuntimeException("❌ Error al conectar con MongoDB: " + e.getMessage());
        }
    }

    // Devuelve única instancia
    public static MongoDBManager getInstance() {
        if (instancia == null) {
            instancia = new MongoDBManager();
        }
        return instancia;
    }

    // Devuelve la base de datos
    public MongoDatabase getDatabase() {
        return database;
    }

    // Cierra conexión
    public void cerrar() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("🔌 Conexión cerrada.");
        }
    }
}
