////////////////////////////////////////////////////////////////////////////////
//
//  Pollen UK - Android pollen forecast
//
//  Copyright (C) 2015	Bill Farmer
//
//  This program is free software; you can redistribute it and/or modify
//  it under the terms of the GNU General Public License as published by
//  the Free Software Foundation; either version 3 of the License, or
//  (at your option) any later version.
//
//  This program is distributed in the hope that it will be useful,
//  but WITHOUT ANY WARRANTY; without even the implied warranty of
//  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
//  GNU General Public License for more details.
//
//  You should have received a copy of the GNU General Public License
//  along with this program.  If not, see <http://www.gnu.org/licenses/>.
//
//  Bill Farmer	 william j farmer [at] yahoo [dot] co [dot] uk.
//
///////////////////////////////////////////////////////////////////////////////

package org.billthefarmer.pollen;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.DisplayMetrics;

import java.util.List;

import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Overlay;

// TextOverlay
public class TextOverlay extends Overlay
{
    private Paint paint;
    private List<String> textList;

    private final DisplayMetrics dm;

    private float xOffset = 10;
    private float yOffset = 10;
    private int colour = 0xff000000;
    private float textWidth = 0;
    private float textHeight = 0;

    private boolean alignBottom = false;
    private boolean alignRight  = false;
    private boolean drawBack    = false;
    
    // Constructor
    public TextOverlay(Context context)
    {
	super();

	// Get the resources
	Resources resources = context.getResources();

	// Get the display metrics
	dm = resources.getDisplayMetrics();

	// Get paint
	paint = new Paint();
	paint.setAntiAlias(true);
 	paint.setTextSize(dm.density * 12);
   }

    // Set text
    public void setText(List<String> textList)
    {
        this.textList = textList;

        textWidth = 0;
        if (drawBack)
        {
            for (String text: textList)
                if (!text.isEmpty() &&
                    paint.measureText(
                        text.substring(0, text.lastIndexOf(" ") + 1)) > textWidth)
                    textWidth = paint.measureText(
                        text.substring(0, text.lastIndexOf(" ") + 1));
        }

        else
        {
            for (String text: textList)
                if (paint.measureText(text) > textWidth)
                    textWidth = paint.measureText(text);
        }

        textHeight = paint.getFontSpacing() * textList.size();
    }

    // Get text
    public List<String> getText()
    {
        return this.textList;
    }

    // Set text size
    public void setTextSize(int fontSize)
    {
        paint.setTextSize(dm.density * fontSize);
    }

    // Set text colour
    public void setTextColor(int color)
    {
        this.colour = color;
        paint.setColor(color);
    }

    // Set alignBottom
    public void setAlignBottom(boolean alignBottom)
    {
	this.alignBottom = alignBottom;
    }

    // Set alignRight
    public void setAlignRight(boolean alignRight)
    {
	this.alignRight = alignRight;
    }

    public void setOffset(final int x, final int y)
    {
        xOffset = dm.density * x;
        yOffset = dm.density * y;
    }

    public void setDrawBack(boolean drawBack)
    {
        this.drawBack = drawBack;
    }

    // Draw
    @Override
    public void draw(Canvas canvas, MapView map, boolean shadow)
    {
	int width = canvas.getWidth();
	int height = canvas.getHeight();

	float x = 0;
	float y = 0;

	if (shadow || textList.isEmpty())
	    return;

	if (alignRight)
	{
	    x = width - xOffset;
	    paint.setTextAlign(Paint.Align.RIGHT);
	}

	else
	{
	    x = xOffset;
	    paint.setTextAlign(Paint.Align.LEFT);
	}

	if (alignBottom)
        {
	    y = height - yOffset;
        }

	else
        {
	    y = paint.getTextSize() + yOffset;
        }

        if (drawBack)
        {
            // Draw background
            paint.setColor(0x7fffffff);
            canvas.drawRoundRect(x - (dm.density * 10),
                                 y - paint.getFontSpacing(),
                                 x + textWidth + paint.measureText("0000") +
                                 (dm.density * 10),
                                 y + textHeight,
                                 dm.density * 10, dm.density * 10, paint);
            paint.setColor(colour);

            // Draw the text
            for (String text: textList)
            {
                if (!text.isEmpty())
                {
                    if (text.substring(text.lastIndexOf(" ")).length() < 5)
                    {
                        canvas.drawText(text.substring(0, text.lastIndexOf(" ")),
                                        x, y, paint);
                        canvas.drawText(text.substring(text.lastIndexOf(" ") + 1),
                                        x + textWidth, y, paint);
                    }

                    else
                        canvas.drawText(text, x, y, paint);
                }

                y += (alignBottom)? -paint.getFontSpacing(): paint.getFontSpacing();
            }
        }

	// Draw the text
        else
        {
            for (String text: textList)
            {
                canvas.drawText(text, x, y, paint);
                y += (alignBottom)? -paint.getFontSpacing(): paint.getFontSpacing();
            }
        }
    }
}
