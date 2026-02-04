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

@app.get('/crawler/latest')
async def get_latest_news():
    """
    Real crawler implementation using requests and BeautifulSoup.
    Targets a sample competition aggregation site (e.g., Saikr) to fetch latest events.
    Falls back to mock data if network request fails.
    """
    import datetime
    import requests
    from bs4 import BeautifulSoup
    
    news_items = []
    
    # 1. Configuration for the target website
    # Switched to use RSS feed from jingsai.org for better stability
    TARGET_URL = "https://www.jingsai.org/feed.php" 
    HEADERS = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
    }

    try:
        # 2. Fetch the RSS feed
        print(f"Fetching RSS from {TARGET_URL}...")
        response = requests.get(TARGET_URL, headers=HEADERS, timeout=10)
        response.raise_for_status() 
        
        # 3. Parse XML
        # Use 'xml' parser if available, else 'lxml-xml' or fallback/html.parser
        # Note: 'features="xml"' is recommended for RSS
        soup = BeautifulSoup(response.content, 'xml')
        
        # 4. Extract Items
        items = soup.find_all('item')
        
        count = 0
        for item in items:
            if count >= 8: break
            
            title = item.find('title').get_text(strip=True)
            link = item.find('link').get_text(strip=True)
            pub_date = item.find('pubDate').get_text(strip=True)
            
            # Simple date cleanup (Fri, 30 Jan 2026 ... -> 2026-01-30)
            # If parsing fails, use original string or today's date
            try:
                # RSS dates are usually RFC 822: "Wed, 02 Oct 2002 08:00:00 EST"
                # We can just simplify or keep it as is. 
                # For this demo, we'll try to keep it simple.
                # Let's clean it up visually if it's too long.
                if len(pub_date) > 16:
                   pub_date = pub_date[:16]
            except:
                pass

            news_items.append({
                "title": f"【竞赛网】{title}",
                "timestamp": pub_date,
                "source": "竞赛网RSS",
                "link": link
            })
            count += 1
            
        if not news_items:
            print("Warning: No items found in RSS feed.")

    except Exception as e:
        print(f"Crawler Error: {e}")
        # Allow fallback to mock data below
        pass
            
        if not news_items:
            print("Warning: No items found with current selectors. Layout might have changed.")

    except Exception as e:
        print(f"Crawler Error: {e}")
        # Allow fallback to mock data below
        pass

    # 5. Fallback Mock Data (if scraping failed or returned nothing)
    if not news_items:
        today = datetime.date.today()
        news_items = [
            {
                "title": "【示例数据】网络抓取失败，显示本地备份 - 2026年MathorCup报名",
                "timestamp": str(today),
                "source": "系统备份"
            },
            {
                "title": "【示例数据】Kaggle LLM Prompt Recovery",
                "timestamp": str(today),
                "source": "Kaggle"
            },
            {
                "title": "【示例数据】蓝桥杯省赛通知",
                "timestamp": str(today),
                "source": "蓝桥杯"
            }
        ]
    
    return news_items
