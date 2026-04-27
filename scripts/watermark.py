#!/usr/bin/env python3
"""
Automated Image Watermarking Utility
Copyright (c) 2025-2026 Pranjal Kumar Shukla (https://github.com/shukla-pranjal/distributed-search-engine)

Overlays a professional, translucent anti-tamper watermark badge onto repository images.
"""

import sys
import os
from PIL import Image, ImageDraw, ImageFont

DEFAULT_WATERMARK = "© Pranjal Kumar Shukla | github.com/shukla-pranjal/distributed-search-engine"

def watermark_image(input_path, output_path=None, watermark_text=DEFAULT_WATERMARK, position="bottom-left"):
    if not os.path.exists(input_path):
        print(f"[ERROR] File not found: {input_path}")
        return False

    if output_path is None:
        output_path = input_path

    # Open image
    img = Image.open(input_path).convert("RGBA")
    width, height = img.size

    # Create transparent overlay layer
    overlay = Image.new("RGBA", img.size, (255, 255, 255, 0))
    draw = ImageDraw.Draw(overlay)

    # Dynamic font sizing based on image width
    font_size = max(14, int(width * 0.022))
    
    # Try loading a clean font, fallback to default
    try:
        font = ImageFont.truetype("DejaVuSans-Bold.ttf", font_size)
    except IOError:
        try:
            font = ImageFont.truetype("FreeSansBold.ttf", font_size)
        except IOError:
            font = ImageFont.load_default()

    # Get text bounding box
    bbox = draw.textbbox((0, 0), watermark_text, font=font)
    text_w = bbox[2] - bbox[0]
    text_h = bbox[3] - bbox[1]

    # Calculate padding and position
    padding_x = 14
    padding_y = 10
    margin = int(width * 0.025)

    if position == "bottom-left":
        x = margin
        y = height - text_h - (2 * padding_y) - margin
    elif position == "top-left":
        x = margin
        y = margin
    elif position == "bottom-right":
        x = width - text_w - (2 * padding_x) - margin
        y = height - text_h - (2 * padding_y) - margin
    else:  # top-right
        x = width - text_w - (2 * padding_x) - margin
        y = margin

    box_coords = [
        x,
        y,
        x + text_w + (2 * padding_x),
        y + text_h + (2 * padding_y)
    ]

    # Draw dark translucent rounded rectangle pill background
    draw.rounded_rectangle(box_coords, radius=8, fill=(15, 23, 42, 210), outline=(56, 189, 248, 180), width=1)

    # Draw watermark text inside the badge
    draw.text((x + padding_x, y + padding_y), watermark_text, font=font, fill=(248, 250, 252, 240))

    # Composite overlay onto original image
    watermarked = Image.alpha_composite(img, overlay).convert("RGB")
    watermarked.save(output_path, quality=95)
    print(f"[SUCCESS] Watermarked: {output_path} ({position})")
    return True

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python3 watermark.py <image_path_or_directory> [position: bottom-left|top-left|bottom-right|top-right]")
        sys.exit(1)

    target = sys.argv[1]
    pos = sys.argv[2] if len(sys.argv) > 2 else "bottom-left"

    if os.path.isdir(target):
        for root, _, files in os.walk(target):
            for f in files:
                if f.lower().endswith(('.png', '.jpg', '.jpeg', '.webp')):
                    watermark_image(os.path.join(root, f), position=pos)
    else:
        watermark_image(target, position=pos)
