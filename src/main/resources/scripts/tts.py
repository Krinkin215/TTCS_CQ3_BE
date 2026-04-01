import asyncio
import edge_tts
import sys
import os

async def generate(word, output_path):
    communicate = edge_tts.Communicate(
        text=word,
        voice="en-US-AriaNeural",
        rate="-10%"
    )
    await communicate.save(output_path)

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Thiếu tham số: word và output_path")
        sys.exit(1)

    word        = sys.argv[1]
    output_path = sys.argv[2]

    asyncio.run(generate(word, output_path))
    print("OK")