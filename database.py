from pymongo import MongoClient
from config.settings import settings

client = MongoClient(settings.MONGO_URI)
database = client[settings.DATABASE_NAME]

platos_collection = database[settings.PLATOS_COLLECTION]
ingredientes_collection = database[settings.INGREDIENTES_COLLECTION]