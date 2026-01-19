from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="zst-ai")

class MatchRequest(BaseModel):
    project_id: int
    top_k: int = 10

@app.get('/health')
async def health():
    return {"status": "ok"}

@app.post('/predict')
async def predict(req: MatchRequest):
    # placeholder: return empty list
    return {"items": []}
