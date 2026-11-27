/*******************************************************************************
 * Copyright 2013 CRESOFT AG
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 *
 * Contributors: CRESOFT AG - initial API and implementation
 ******************************************************************************/
package org.entirej.ide.ui.editors.preview;

import java.util.List;

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.FigureUtilities;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.LineBorder;
import org.eclipse.draw2d.XYLayout;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Display;
import org.entirej.framework.dev.renderer.definition.EJDevPreviewKind;

public class PreviewNodeFigure extends Figure
{
    private static final List<String> DEFAULT_OPTIONS = java.util.Arrays.asList("Option", "Option");

    private PreviewNode model;
    private Color       appComponentBackground;
    private boolean     selected;

    public PreviewNodeFigure(PreviewNode model)
    {
        this.model = model;
        setOpaque(true);
        setLayoutManager(new XYLayout());
        applyBorder();
        applyTheme();
        applyToolTip();
    }

    public void setModel(PreviewNode model)
    {
        this.model = model;
        applyBorder();
        applyTheme();
        applyToolTip();
        repaint();
    }

    public void setSelected(boolean selected)
    {
        if (this.selected != selected)
        {
            this.selected = selected;
            repaint();
        }
    }

    @Override
    public void removeNotify()
    {
        if (appComponentBackground != null && !appComponentBackground.isDisposed())
        {
            appComponentBackground.dispose();
        }
        super.removeNotify();
    }

    @Override
    protected void paintFigure(Graphics graphics)
    {
        Rectangle area = getClientArea().getCopy();
        EJDevPreviewKind kind = model.getKind();

        graphics.setBackgroundColor(background(kind));
        graphics.fillRectangle(area);
        if (model.isPaintBorder())
        {
            graphics.setForegroundColor(ColorConstants.gray);
            int frameTop = model.getPreviewTheme() != null && "Group".equals(model.getThemeSelector())
                    ? model.getPreviewTheme().box("Group-Frame", model.getThemeVariant(), "margin")[0] : 0;
            graphics.drawRectangle(area.x, area.y + frameTop, Math.max(1, area.width - 1), Math.max(1, area.height - frameTop - 1));
        }

        paintKind(graphics, contentArea(area), kind);
        if (kind == EJDevPreviewKind.SPLIT)
        {
            drawSplitDividers(graphics, area);
        }
    }

    @Override
    protected void paintBorder(Graphics graphics)
    {
        super.paintBorder(graphics);
        if (!selected)
        {
            return;
        }

        Rectangle area = getBounds().getCopy().shrink(1, 1);
        graphics.pushState();
        try
        {
            graphics.setForegroundColor(Display.getDefault().getSystemColor(SWT.COLOR_LIST_SELECTION));
            graphics.setLineWidth(2);
            graphics.drawRectangle(area);
        }
        finally
        {
            graphics.popState();
        }
    }

    /**
     * The rectangle {@link #paintKind} draws into. Kept in one place so that hit testing
     * (see {@link #getTabIndexAt}) uses exactly the same geometry as painting.
     */
    private Rectangle contentArea(Rectangle area)
    {
        Rectangle content = area.getCopy();
        if (model.isPaintBorder() && model.getPreviewTheme() == null)
        {
            content.shrink(5, 5);
        }
        return content;
    }

    private void paintKind(Graphics graphics, Rectangle area, EJDevPreviewKind kind)
    {
        String text = model.getControlText() == null ? model.getDisplayName() : model.getControlText();
        if (model.getPreviewTheme() != null && paintThemedControl(graphics, area, kind, text)) return;
        switch (kind)
        {
            case TEXT_FIELD:
            case NUMBER_FIELD:
            case DATE_FIELD:
            case DATE_TIME_FIELD:
                if (model.isPaintControlLabel())
                {
                    drawTitle(graphics, area, text);
                    drawInsetBox(graphics, area.x, area.y + 18, area.width, 22);
                }
                else
                {
                    drawInsetBox(graphics, area.x, area.y, area.width, Math.max(1, Math.min(22, area.height)));
                }
                break;
            case TEXT_AREA:
                if (model.isPaintControlLabel())
                {
                    drawTitle(graphics, area, text);
                    drawInsetBox(graphics, area.x, area.y + 18, area.width, Math.max(34, area.height - 20));
                    drawLine(graphics, area.x + 6, area.y + 31, area.x + area.width - 8, area.y + 31);
                    drawLine(graphics, area.x + 6, area.y + 43, area.x + area.width - 24, area.y + 43);
                }
                else
                {
                    drawInsetBox(graphics, area.x, area.y, area.width, Math.max(34, area.height));
                    drawLine(graphics, area.x + 6, area.y + 13, area.x + area.width - 8, area.y + 13);
                    drawLine(graphics, area.x + 6, area.y + 25, area.x + area.width - 24, area.y + 25);
                }
                break;
            case HTML:
                if (isHtmlViewRenderer())
                {
                    drawInsetBox(graphics, area.x, area.y, area.width, Math.max(34, area.height));
                    graphics.setForegroundColor(ColorConstants.black);
                    graphics.drawText(text, area.x + 5, area.y + 5);
                }
                else if (model.isPaintControlLabel())
                {
                    drawTitle(graphics, area, text);
                    drawInsetBox(graphics, area.x, area.y + 18, area.width, Math.max(34, area.height - 20));
                    drawLine(graphics, area.x + 6, area.y + 31, area.x + area.width - 8, area.y + 31);
                    drawLine(graphics, area.x + 6, area.y + 43, area.x + area.width - 24, area.y + 43);
                }
                else
                {
                    drawInsetBox(graphics, area.x, area.y, area.width, Math.max(34, area.height));
                    drawLine(graphics, area.x + 6, area.y + 13, area.x + area.width - 8, area.y + 13);
                    drawLine(graphics, area.x + 6, area.y + 25, area.x + area.width - 24, area.y + 25);
                }
                break;
            case COMBO:
                if (model.isPaintControlLabel())
                {
                    drawTitle(graphics, area, text);
                    drawInsetBox(graphics, area.x, area.y + 18, area.width, 22);
                    graphics.drawLine(area.x + area.width - 18, area.y + 22, area.x + area.width - 10, area.y + 22);
                    graphics.drawLine(area.x + area.width - 18, area.y + 22, area.x + area.width - 14, area.y + 29);
                    graphics.drawLine(area.x + area.width - 10, area.y + 22, area.x + area.width - 14, area.y + 29);
                }
                else
                {
                    drawInsetBox(graphics, area.x, area.y, area.width, Math.max(1, Math.min(22, area.height)));
                    graphics.drawLine(area.x + area.width - 18, area.y + 4, area.x + area.width - 10, area.y + 4);
                    graphics.drawLine(area.x + area.width - 18, area.y + 4, area.x + area.width - 14, area.y + 11);
                    graphics.drawLine(area.x + area.width - 10, area.y + 4, area.x + area.width - 14, area.y + 11);
                }
                break;
            case CHECKBOX:
                drawInsetBox(graphics, area.x, area.y + 2, 13, 13);
                graphics.drawText(text, area.x + 20, area.y);
                break;
            case RADIO_GROUP:
                drawRadioGroup(graphics, area, text);
                break;
            case BUTTON:
                if (model.isPaintControlLabel())
                {
                    drawInsetBox(graphics, area.x, area.y + 4, Math.min(area.width, 110), 26);
                    graphics.drawText(text, area.x + 10, area.y + 10);
                }
                else
                {
                    int height = Math.max(1, Math.min(24, area.height));
                    drawInsetBox(graphics, area.x, area.y, Math.max(1, area.width), height);
                    graphics.drawText(text, area.x + 5, area.y + Math.max(2, (height - 14) / 2));
                }
                break;
            case LABEL:
                graphics.drawText(text, alignedTextX(area, text), area.y + 3);
                break;
            case TABLE:
            case TREE:
            case LIST:
                drawTableLikeRenderer(graphics, area, kind, text);
                break;
            case IMAGE:
                drawImagePlaceholder(graphics, area);
                break;
            case CHART:
                boolean chartHeading = model.isDesignHintsVisible() || model.isPaintContainerTitle();
                if (chartHeading) drawTitle(graphics, area, text);
                int chartTop = chartHeading ? 18 : 0;
                drawInsetBox(graphics, area.x, area.y + chartTop, area.width, Math.max(42, area.height - chartTop - 2));
                int baseLine = area.y + area.height - 8;
                graphics.drawLine(area.x + 10, baseLine, area.x + area.width - 8, baseLine);
                graphics.drawLine(area.x + 10, area.y + chartTop + 10, area.x + 10, baseLine);
                // drawInsetBox leaves the background white; the bars would be invisible without this.
                graphics.setBackgroundColor(ColorConstants.lightGray);
                graphics.fillRectangle(area.x + 22, baseLine - 20, 14, 20);
                graphics.fillRectangle(area.x + 46, baseLine - 34, 14, 34);
                graphics.fillRectangle(area.x + 70, baseLine - 26, 14, 26);
                break;
            case SPLIT:
                if (shouldPaintContainerTitle())
                {
                    drawTitle(graphics, area, text);
                }
                if (model.getChildren().isEmpty())
                {
                    drawEmptySplitDivider(graphics, area);
                }
                break;
            case TAB_FOLDER:
                if (shouldPaintContainerTitle())
                {
                    drawTitle(graphics, area, text);
                }
                drawTabs(graphics, area, tabStripOffset());
                break;
            case STACKED:
                if (model.getControlText() != null)
                {
                    // EJRWTStackedItemRendererDefinition previews a text-mode item, not a
                    // stacked canvas. Canvas chrome cannot fit in a normal 22-pixel item row.
                    drawInsetBox(graphics, area.x, area.y, area.width, Math.max(1, area.height));
                    graphics.drawText("STACK-TEXT-MODE", area.x + 4, area.y + 3);
                }
                else
                {
                    if (model.isDesignHintsVisible()) drawTitle(graphics, area, "<STACKED_COMPONENT>");
                    drawTabs(graphics, area, tabStripOffset());
                }
                break;
            case DRAWER:
                drawDrawer(graphics, area);
                break;
            case FORM_CONTAINER:
            case CANVAS:
            case GROUP:
            case BLOCK:
                if (shouldPaintContainerTitle())
                {
                    if (model.getTitleBarMode() == PreviewNode.TITLE_BAR_NONE)
                    {
                        drawTitle(graphics, area, text);
                    }
                    else
                    {
                        drawSectionTitleBar(graphics, area, text);
                    }
                }
                break;
            case TAB_PAGE:
                if (model.isDesignHintsVisible())
                {
                    drawTitle(graphics, area, text);
                    graphics.drawRectangle(area.x, area.y + 18, Math.min(70, area.width - 1), 18);
                    graphics.drawText("Tab", area.x + 8, area.y + 21);
                }
                break;
            case APP_COMPONENT:
            case MENU_TREE:
            case TOOLBAR:
            case STATUS_BAR:
            case BANNER:
                if (model.isDesignHintsVisible() || model.isPaintControlLabel()) drawAppComponent(graphics, area);
                break;
            case SEPARATOR:
                if (model.isPaintControlLabel())
                {
                    graphics.drawText(text, area.x, area.y);
                    graphics.drawLine(area.x, area.y + 18, area.x + area.width, area.y + 18);
                }
                else if (model.isVerticalOrientation())
                {
                    int x = area.x + Math.max(0, area.width / 2);
                    graphics.setForegroundColor(ColorConstants.gray);
                    graphics.drawLine(x, area.y, x, area.y + area.height);
                }
                else
                {
                    int y = area.y + Math.max(0, area.height / 2);
                    graphics.setForegroundColor(ColorConstants.gray);
                    graphics.drawLine(area.x, y, area.x + area.width, y);
                }
                break;
            case SPACE:
            case SPACER:
                if (model.isPaintControlLabel())
                {
                    graphics.setForegroundColor(ColorConstants.lightGray);
                    graphics.drawLine(area.x, area.y, area.x + area.width, area.y + area.height);
                    graphics.drawLine(area.x, area.y + area.height, area.x + area.width, area.y);
                    graphics.setForegroundColor(ColorConstants.gray);
                    graphics.drawText(text, area.x + 4, area.y + 4);
                }
                break;
            default:
                drawUnknownRenderer(graphics, area, text);
                break;
        }
    }

    private void drawUnknownRenderer(Graphics graphics, Rectangle area, String text)
    {
        drawInsetBox(graphics, area.x, area.y, Math.max(1, area.width), Math.max(24, area.height));
        graphics.setForegroundColor(ColorConstants.black);
        graphics.drawText(text, area.x + 5, area.y + 5);

        String renderer = model.getDescriptor().getRendererName();
        if (renderer != null && renderer.trim().length() > 0 && !renderer.equals(text))
        {
            graphics.setForegroundColor(ColorConstants.darkGray);
            graphics.drawText(renderer, area.x + 5, area.y + 21);
        }
    }

    private void drawTitle(Graphics graphics, Rectangle area, String text)
    {
        graphics.setForegroundColor(ColorConstants.black);
        int x = area.x + 2;
        if (model.getPreviewTheme() != null && "Group".equals(model.getThemeSelector()))
        {
            PreviewTheme theme = model.getPreviewTheme();
            x = area.x + theme.box("Group-Label", model.getThemeVariant(), "margin")[3]
                    + theme.box("Group-Label", model.getThemeVariant(), "padding")[3];
        }
        graphics.drawText(text, x, area.y + 1);
    }

    /**
     * An Eclipse Forms Section title bar: the expand affordance (twistie triangle or tree-node
     * plus/minus box), the title, and the rule under it.
     */
    private void drawSectionTitleBar(Graphics graphics, Rectangle area, String text)
    {
        int textX = area.x + 2;
        int mode = model.getTitleBarMode();
        boolean expanded = model.isTitleBarExpanded();

        if (mode == PreviewNode.TITLE_BAR_TWISTIE)
        {
            int top = area.y + 3;
            graphics.setForegroundColor(ColorConstants.darkGray);
            graphics.setBackgroundColor(ColorConstants.darkGray);
            int[] points = expanded ? new int[] { area.x + 2, top + 2, area.x + 12, top + 2, area.x + 7, top + 9 }
                    : new int[] { area.x + 3, top, area.x + 10, top + 5, area.x + 3, top + 10 };
            graphics.fillPolygon(points);
            textX = area.x + 16;
        }
        else if (mode == PreviewNode.TITLE_BAR_TREE_NODE)
        {
            graphics.setForegroundColor(ColorConstants.gray);
            graphics.drawRectangle(area.x + 2, area.y + 3, 10, 10);
            graphics.setForegroundColor(ColorConstants.black);
            graphics.drawLine(area.x + 4, area.y + 8, area.x + 10, area.y + 8);
            if (!expanded)
            {
                graphics.drawLine(area.x + 7, area.y + 5, area.x + 7, area.y + 11);
            }
            textX = area.x + 16;
        }

        graphics.setForegroundColor(ColorConstants.black);
        graphics.drawText(text, textX, area.y + 1);
        graphics.setForegroundColor(ColorConstants.buttonDarker);
        int lineY = area.y + (model.getPreviewTheme() == null ? 16 : model.getPreviewTheme().textHeight("Label", null) + 2);
        graphics.drawLine(area.x, lineY, area.x + area.width, lineY);
    }

    /**
     * The radio group's real choices when the renderer supplied them, honouring the horizontal or
     * vertical row layout and the optional titled frame.
     */
    private void drawRadioGroup(Graphics graphics, Rectangle area, String text)
    {
        if (model.getPreviewTheme() != null)
        {
            drawThemedRadioGroup(graphics, area, text);
            return;
        }
        Rectangle body = area.getCopy();
        if (model.isOptionsFramed())
        {
            graphics.setForegroundColor(ColorConstants.gray);
            graphics.drawRectangle(area.x, area.y + 6, Math.max(1, area.width - 1), Math.max(1, area.height - 7));
            if (text != null)
            {
                graphics.setBackgroundColor(background(model.getKind()));
                graphics.fillRectangle(area.x + 6, area.y, textWidth(text) + 4, 12);
                graphics.setForegroundColor(ColorConstants.black);
                graphics.drawText(text, area.x + 8, area.y);
            }
            body.shrink(6, 0);
            body.y += 18;
            body.height = Math.max(0, body.height - 18);
        }
        else if (model.isPaintControlLabel())
        {
            drawTitle(graphics, area, text);
            body.y += 18;
            body.height = Math.max(0, body.height - 18);
        }

        List<String> options = model.getOptionLabels();
        if (options.isEmpty())
        {
            options = DEFAULT_OPTIONS;
        }

        boolean horizontal = !model.isVerticalOrientation();
        int x = body.x + 2;
        int y = body.y + 2;
        for (String option : options)
        {
            if (horizontal && x + 14 + textWidth(option) > body.x + body.width)
            {
                break;
            }
            if (y + Math.max(12, FigureUtilities.getTextExtents(option, getFont()).height) > body.y + body.height)
            {
                break;
            }
            graphics.setForegroundColor(ColorConstants.gray);
            graphics.drawOval(x, y + 2, 10, 10);
            graphics.setForegroundColor(ColorConstants.black);
            graphics.drawText(option, x + 16, y);
            if (horizontal)
            {
                x += 16 + textWidth(option) + 10;
            }
            else
            {
                y += 18;
            }
        }
    }

    private void applyBorder()
    {
        // The themed solver already includes CSS borders in its child-area insets. A Draw2D
        // LineBorder would shift XYLayout's client origin again, adding the same border twice.
        setBorder(model != null && model.isPaintBorder() && model.getPreviewTheme() == null ? new LineBorder(ColorConstants.gray) : null);
    }

    private void applyTheme()
    {
        PreviewTheme theme = model.getPreviewTheme();
        if (theme == null) setFont(null);
        else if (Display.getCurrent() != null) setFont(theme.font(model.getThemeSelector(), model.getThemeVariant()));
    }

    private void applyToolTip()
    {
        String name = model.getDescriptor().getName();
        setToolTip(name == null || name.isEmpty() ? null : new org.eclipse.draw2d.Label(name));
    }

    private boolean paintThemedControl(Graphics graphics, Rectangle area, EJDevPreviewKind kind, String text)
    {
        PreviewTheme theme = model.getPreviewTheme();
        int[] padding = theme.box(model.getThemeSelector(), model.getThemeVariant(), "padding");
        int textHeight = FigureUtilities.getTextExtents("Mg", getFont()).height;
        int textY = area.y + Math.max(0, (area.height - textHeight) / 2);
        switch (kind)
        {
            case TEXT_FIELD:
            case NUMBER_FIELD:
            case DATE_FIELD:
            case DATE_TIME_FIELD:
            case TEXT_AREA:
                drawInsetBox(graphics, area.x, area.y, area.width, Math.max(1, area.height));
                return true;
            case COMBO:
                drawInsetBox(graphics, area.x, area.y, area.width, Math.max(1, area.height));
                int right = area.x + area.width - 7, cy = area.y + area.height / 2;
                graphics.drawLine(right - 6, cy - 2, right, cy - 2);
                graphics.drawLine(right - 6, cy - 2, right - 3, cy + 2);
                graphics.drawLine(right, cy - 2, right - 3, cy + 2);
                return true;
            case BUTTON:
                drawInsetBox(graphics, area.x, area.y, area.width, Math.max(1, area.height));
                graphics.drawText(text, area.x + Math.max(padding[3], (area.width - textWidth(text)) / 2), textY);
                return true;
            case CHECKBOX:
                drawInsetBox(graphics, area.x + padding[3], area.y + Math.max(0, (area.height - 13) / 2), 13, 13);
                graphics.drawText(text, area.x + padding[3] + 13 + theme.spacing(model.getThemeSelector(), model.getThemeVariant(), 7), textY);
                return true;
            case LABEL:
                graphics.drawText(text, alignedTextX(area, text), textY);
                return true;
            default:
                return false;
        }
    }

    private void drawThemedRadioGroup(Graphics graphics, Rectangle area, String text)
    {
        PreviewTheme theme = model.getPreviewTheme();
        String variant = model.getThemeVariant();
        int[] insets = model.isOptionsFramed() ? theme.groupInsets(0, variant) : new int[4];
        if (model.isOptionsFramed())
        {
            if (theme.border("Group-Frame", variant) > 0)
            {
                graphics.setForegroundColor(ColorConstants.gray);
                graphics.drawRectangle(area.x, area.y + insets[0] / 2, Math.max(1, area.width - 1), Math.max(1, area.height - insets[0] / 2 - 1));
            }
            graphics.setForegroundColor(ColorConstants.black);
            graphics.drawText(text, area.x + 10, area.y);
        }
        List<String> options = model.getOptionLabels().isEmpty() ? DEFAULT_OPTIONS : model.getOptionLabels();
        int rowHeight = theme.controlHeight("Button[RADIO]", variant);
        int[] padding = theme.box("Button[RADIO]", variant, "padding");
        int x = area.x + insets[3], y = area.y + insets[0];
        for (String option : options)
        {
            int width = theme.radioWidth(option, variant);
            if (y + rowHeight > area.bottom() - insets[2] || x + width > area.right() - insets[1]) break;
            graphics.setForegroundColor(ColorConstants.gray);
            graphics.drawOval(x + padding[3], y + Math.max(0, (rowHeight - 13) / 2), 12, 12);
            graphics.setForegroundColor(ColorConstants.black);
            graphics.drawText(option, x + padding[3] + 13 + theme.spacing("Button[RADIO]", variant, 7), y + padding[0]);
            if (model.isVerticalOrientation()) y += rowHeight + 3;
            else x += width + 3;
        }
    }

    private void drawInsetBox(Graphics graphics, int x, int y, int width, int height)
    {
        graphics.setBackgroundColor(ColorConstants.white);
        graphics.fillRectangle(x, y, Math.max(1, width), Math.max(1, height));
        graphics.setForegroundColor(ColorConstants.gray);
        graphics.drawRectangle(x, y, Math.max(1, width) - 1, Math.max(1, height) - 1);
    }

    private void drawImagePlaceholder(Graphics graphics, Rectangle area)
    {
        int width = Math.max(1, area.width);
        int height = Math.max(1, area.height);
        drawInsetBox(graphics, area.x, area.y, width, height);

        if (width < 6 || height < 6)
        {
            return;
        }

        int inset = Math.max(2, Math.min(8, Math.min(width, height) / 5));
        int left = area.x + inset;
        int right = area.x + width - inset - 1;
        int top = area.y + inset;
        int bottom = area.y + height - inset - 1;
        int peakX = area.x + width / 2;
        int peakY = area.y + height / 2;

        graphics.setForegroundColor(ColorConstants.gray);
        graphics.drawLine(left, bottom, peakX, peakY);
        graphics.drawLine(peakX, peakY, right, bottom);

        if (width >= 12 && height >= 12)
        {
            int diameter = Math.max(2, Math.min(6, (Math.min(width, height) - 4) / 2));
            graphics.drawOval(right - diameter, top, diameter, diameter);
        }
    }

    private boolean shouldPaintContainerTitle()
    {
        return model.isPaintContainerTitle();
    }

    /**
     * Vertical offset of the tab strip from the top of the content area. STACKED always draws a
     * title above its tabs; TAB_FOLDER only when it paints a container title.
     */
    private int tabStripOffset()
    {
        if (model.getPreviewTheme() != null)
            return model.getKind() == EJDevPreviewKind.STACKED && model.isDesignHintsVisible() || shouldPaintContainerTitle() ? model.getPreviewTheme().textHeight("Label", null) + 2 : 0;
        if (model.getKind() == EJDevPreviewKind.STACKED && model.isDesignHintsVisible())
        {
            return 18;
        }
        return shouldPaintContainerTitle() ? 18 : 0;
    }

    /**
     * Y coordinate of the simulated tab strip. Shared by painting and hit testing.
     */
    private int tabStripY(Rectangle area, int offset)
    {
        return model.isTabsAtBottom() ? area.y + Math.max(0, area.height - tabHeight() - 1) : area.y + offset;
    }

    private void drawTabs(Graphics graphics, Rectangle area, int offset)
    {
        int tabX = area.x;
        int tabY = tabStripY(area, offset);
        int maxRight = area.x + area.width - 1;
        int selectedIndex = model.getSelectedTabIndex();
        int height = tabHeight();
        int navigationWidth = tabNavigationWidth(area);
        int[] widths = visibleTabWidths(area, navigationWidth);
        org.eclipse.swt.graphics.Font originalFont = graphics.getFont();
        for (int i = 0; i < model.getTabLabels().size(); i++)
        {
            String label = model.getTabLabels().get(i);
            int width = widths[i];
            if (width == 0) continue;
            boolean selected = i == selectedIndex;
            if (model.getPreviewTheme() != null)
                graphics.setFont(model.getPreviewTheme().font(selected ? "CTabItem:selected" : "CTabItem", null));
            graphics.setBackgroundColor(selected ? ColorConstants.white : ColorConstants.buttonLightest);
            graphics.fillRectangle(tabX, tabY, width, height);
            graphics.setForegroundColor(ColorConstants.gray);
            graphics.drawRectangle(tabX, tabY, width, height);
            graphics.setForegroundColor(ColorConstants.black);
            int[] padding = model.getPreviewTheme() == null ? new int[] {3, 6, 3, 6}
                    : model.getPreviewTheme().box(selected ? "CTabItem:selected" : "CTabItem", null, "padding");
            graphics.pushState();
            graphics.clipRect(new Rectangle(tabX + 1, tabY + 1, Math.max(0, width - 2), Math.max(0, height - 2)));
            graphics.drawText(label, tabX + padding[3], tabY + padding[0]);
            graphics.popState();
            if (selected)
            {
                // Erase the folder edge under (or above) the active tab so it reads as connected.
                int edgeY = model.isTabsAtBottom() ? tabY : tabY + height;
                graphics.setForegroundColor(ColorConstants.white);
                graphics.drawLine(tabX + 1, edgeY, tabX + width - 1, edgeY);
            }
            tabX += width - 1;
        }
        if (navigationWidth > 0)
        {
            drawTabArrow(graphics, maxRight - 2 * navigationWidth, tabY, navigationWidth, height, false, selectedIndex > 0);
            drawTabArrow(graphics, maxRight - navigationWidth, tabY, navigationWidth, height, true,
                    selectedIndex < model.getTabLabels().size() - 1);
        }
        if (model.getTabLabels().isEmpty() && model.isDesignHintsVisible())
        {
            graphics.drawRectangle(area.x, tabY, Math.min(70, area.width - 1), height);
            graphics.drawText("Tab", area.x + 8, tabY + 3);
        }
        graphics.setForegroundColor(ColorConstants.gray);
        int edgeY = model.isTabsAtBottom() ? tabY - 1 : tabY + height + 1;
        graphics.drawLine(area.x, edgeY, area.x + area.width, edgeY);
        graphics.setFont(originalFont);
    }

    // Keep the active page visible when captions exceed the strip width. Previously the
    // painter and hit tester stopped at the first non-fitting tab, making later Builder
    // stack pages unreachable. Navigation changes pages, not the preview root/selection mode.
    private int tabNavigationWidth(Rectangle area)
    {
        long total = 0;
        for (String label : model.getTabLabels()) total += tabWidth(label) - 1;
        return total + 1 > Math.max(0, area.width - 1) ? Math.min(22, Math.max(0, (area.width - 1) / 3)) : 0;
    }

    private int[] visibleTabWidths(Rectangle area, int navigationWidth)
    {
        int[] widths = new int[model.getTabLabels().size()];
        if (widths.length == 0 || area.width < 2) return widths;
        int available = Math.max(1, area.width - 1 - 2 * navigationWidth);
        int first = 0;
        if (navigationWidth > 0)
        {
            first = Math.max(0, Math.min(widths.length - 1, model.getSelectedTabIndex()));
            int used = Math.min(available, tabWidth(model.getTabLabels().get(first)));
            while (first > 0)
            {
                int previous = tabWidth(model.getTabLabels().get(first - 1));
                if (used + previous - 1 > available) break;
                used += previous - 1;
                first--;
            }
        }
        for (int i = first; i < widths.length; i++)
        {
            int width = tabWidth(model.getTabLabels().get(i));
            if (i == first) width = Math.min(width, available);
            if (width > available) break;
            widths[i] = width;
            available -= width - 1;
        }
        return widths;
    }

    private void drawTabArrow(Graphics graphics, int x, int y, int width, int height, boolean next, boolean enabled)
    {
        graphics.setBackgroundColor(ColorConstants.buttonLightest);
        graphics.fillRectangle(x, y, width, height);
        graphics.setForegroundColor(ColorConstants.gray);
        graphics.drawRectangle(x, y, width, height);
        graphics.setForegroundColor(enabled ? ColorConstants.black : ColorConstants.lightGray);
        int centerX = x + width / 2, centerY = y + height / 2;
        int direction = next ? 1 : -1;
        graphics.drawLine(centerX - direction * 2, centerY - 4, centerX + direction * 2, centerY);
        graphics.drawLine(centerX + direction * 2, centerY, centerX - direction * 2, centerY + 4);
    }

    /**
     * Draws a sash line in the gutter between each pair of adjacent panes, mirroring the
     * SashForm the SWT preview builds. Child bounds are model-absolute, so they are mapped
     * onto the figure's client area via the parent's model origin.
     */
    private void drawSplitDividers(Graphics graphics, Rectangle area)
    {
        List<PreviewNode> children = model.getVisibleChildren();
        if (children.size() < 2)
        {
            return;
        }

        boolean horizontal = model.getColumns() > 1;
        int originX = model.getBounds().getX();
        int originY = model.getBounds().getY();

        graphics.setForegroundColor(ColorConstants.buttonDarker);
        for (int i = 0; i < children.size() - 1; i++)
        {
            PreviewBounds before = children.get(i).getBounds();
            PreviewBounds after = children.get(i + 1).getBounds();
            if (horizontal)
            {
                int endOfBefore = before.getX() + before.getWidth();
                int x = area.x + ((endOfBefore + after.getX()) / 2) - originX;
                graphics.drawLine(x, area.y, x, area.y + area.height);
            }
            else
            {
                int endOfBefore = before.getY() + before.getHeight();
                int y = area.y + ((endOfBefore + after.getY()) / 2) - originY;
                graphics.drawLine(area.x, y, area.x + area.width, y);
            }
        }
    }

    private void drawEmptySplitDivider(Graphics graphics, Rectangle area)
    {
        graphics.setForegroundColor(ColorConstants.gray);
        int top = shouldPaintContainerTitle() ? area.y + 19 : area.y;
        if (model.isVerticalOrientation())
        {
            int y = top + Math.max(0, (area.y + area.height - top) / 2);
            graphics.drawLine(area.x, y, area.x + area.width, y);
        }
        else
        {
            int x = area.x + area.width / 2;
            graphics.drawLine(x, top, x, area.y + area.height - 1);
        }
    }

    private int alignedTextX(Rectangle area, String text)
    {
        if (text == null || model.getTextAlignment() == PreviewNode.TEXT_ALIGN_LEFT)
        {
            return area.x;
        }
        int slack = Math.max(0, area.width - textWidth(text));
        return model.getTextAlignment() == PreviewNode.TEXT_ALIGN_CENTER ? area.x + (slack / 2) : area.x + slack;
    }

    private int textWidth(String text)
    {
        if (text == null)
        {
            return 0;
        }
        // getFont() is only guaranteed once the figure is attached to a viewer.
        return getFont() == null ? text.length() * 7 : FigureUtilities.getTextWidth(text, getFont());
    }

    private boolean isHtmlViewRenderer()
    {
        String renderer = model.getDescriptor().getRendererName();
        if (renderer == null)
        {
            return false;
        }
        String normalized = renderer.toLowerCase();
        return normalized.indexOf("htmlview") > -1 || normalized.indexOf("html view") > -1 || normalized.indexOf("exthtmlview") > -1;
    }

    private void drawTableLikeRenderer(Graphics graphics, Rectangle area, EJDevPreviewKind kind, String text)
    {
        List<String> labels = model.getColumnLabels();
        if (labels.isEmpty())
        {
            boolean heading = model.isDesignHintsVisible() || model.isPaintContainerTitle() && model.isPaintControlLabel();
            if (heading) drawTitle(graphics, area, text);
            int top = heading ? 18 : 0;
            drawInsetBox(graphics, area.x, area.y + top, area.width, Math.max(36, area.height - top - (heading ? 2 : 0)));
            if (kind == EJDevPreviewKind.LIST)
            {
                graphics.drawLine(area.x + 6, area.y + top + 36, area.x + area.width - 8, area.y + top + 36);
                graphics.drawLine(area.x + 6, area.y + top + 51, area.x + area.width - 8, area.y + top + 51);
            }
            return;
        }

        int tableHeight = Math.max(36, area.height);
        int headerHeight = 28;
        int rowHeight = 22;
        int right = area.x + Math.max(1, area.width) - 1;
        int bottom = area.y + tableHeight - 1;

        drawInsetBox(graphics, area.x, area.y, area.width, tableHeight);

        graphics.setForegroundColor(ColorConstants.lightGray);
        graphics.drawLine(area.x, area.y + headerHeight, right, area.y + headerHeight);
        for (int y = area.y + headerHeight + rowHeight; y < bottom; y += rowHeight)
        {
            graphics.drawLine(area.x, y, right, y);
        }

        graphics.setForegroundColor(ColorConstants.gray);
        int count = Math.max(1, labels.size());
        for (int i = 1; i < count; i++)
        {
            int x = area.x + (area.width * i) / count;
            graphics.drawLine(x, area.y, x, bottom);
        }

        graphics.setForegroundColor(ColorConstants.black);
        for (int i = 0; i < labels.size(); i++)
        {
            int left = area.x + (area.width * i) / count;
            int next = area.x + (area.width * (i + 1)) / count;
            int maxChars = Math.max(1, (next - left - 12) / 7);
            String label = shortText(labels.get(i), maxChars);
            int slack = Math.max(0, (next - left) - 14 - textWidth(label));
            int offset;
            switch (model.getColumnAlignment(i))
            {
                case PreviewNode.TEXT_ALIGN_CENTER:
                    offset = slack / 2;
                    break;
                case PreviewNode.TEXT_ALIGN_RIGHT:
                    offset = slack;
                    break;
                default:
                    offset = 0;
                    break;
            }
            graphics.drawText(label, left + 7 + offset, area.y + 6);
        }
    }

    public int getTabIndexAt(int x, int y)
    {
        if (model.getKind() == EJDevPreviewKind.STACKED && model.getControlText() != null)
        {
            return -1;
        }
        if (model.getKind() != EJDevPreviewKind.TAB_FOLDER && model.getKind() != EJDevPreviewKind.STACKED)
        {
            return -1;
        }

        Rectangle area = contentArea(getClientArea().getCopy());
        int tabX = area.x;
        int tabY = tabStripY(area, tabStripOffset());
        if (y < tabY || y > tabY + tabHeight())
        {
            return -1;
        }

        int maxRight = area.x + area.width - 1;
        int navigationWidth = tabNavigationWidth(area);
        if (navigationWidth > 0 && x >= maxRight - 2 * navigationWidth && x < maxRight)
        {
            int selected = model.getSelectedTabIndex();
            int target = selected + (x < maxRight - navigationWidth ? -1 : 1);
            return target >= 0 && target < model.getTabLabels().size() ? target : -1;
        }
        int[] widths = visibleTabWidths(area, navigationWidth);
        for (int i = 0; i < model.getTabLabels().size(); i++)
        {
            int width = widths[i];
            if (width == 0) continue;
            if (x >= tabX && x <= tabX + width)
            {
                return i;
            }
            tabX += width - 1;
        }
        return -1;
    }

    private int tabHeight() { return model.getPreviewTheme() == null ? 20 : model.getPreviewTheme().tabHeight(); }

    private int tabWidth(String label)
    {
        PreviewTheme theme = model.getPreviewTheme();
        if (theme == null) return Math.max(48, Math.min(120, label.length() * 7 + 18));
        int[] padding = theme.box("CTabItem:selected", null, "padding");
        return Math.max(24, theme.textWidth("CTabItem:selected", null, label) + padding[1] + padding[3] + 2);
    }

    private void drawDrawer(Graphics graphics, Rectangle area)
    {
        int y = area.y;
        for (String label : model.getTabLabels())
        {
            int height = Math.max(22, Math.min(80, (label.length() * 7) + 18));
            if (y + height > area.y + area.height)
            {
                break;
            }
            graphics.setBackgroundColor(ColorConstants.buttonLightest);
            graphics.fillRectangle(area.x, y, Math.min(32, area.width), height);
            graphics.setForegroundColor(ColorConstants.gray);
            graphics.drawRectangle(area.x, y, Math.min(32, area.width) - 1, height - 1);
            graphics.setForegroundColor(ColorConstants.black);
            graphics.drawText(shortLabel(label), area.x + 4, y + 4);
            y += height + 1;
        }
    }

    private String shortLabel(String label)
    {
        if (label == null)
        {
            return "";
        }
        return label.length() > 3 ? label.substring(0, 3) : label;
    }

    private String shortText(String text, int maxChars)
    {
        if (text == null)
        {
            return "";
        }
        if (text.length() <= maxChars)
        {
            return text;
        }
        if (maxChars <= 3)
        {
            return text.substring(0, maxChars);
        }
        return text.substring(0, maxChars - 3) + "...";
    }

    private void drawAppComponent(Graphics graphics, Rectangle area)
    {
        graphics.setForegroundColor(ColorConstants.black);
        graphics.drawText(appComponentLabel(), area.x + 2, area.y + 2);
    }

    private String appComponentLabel()
    {
        String label = model.getDisplayName();
        String renderer = model.getDescriptor().getRendererName();
        if (renderer != null && renderer.trim().length() > 0)
        {
            if (label == null || label.equals(model.getDescriptor().getName()) || label.equals(model.getKind().name()))
            {
                return String.format("<%s>", renderer);
            }
        }
        return label == null ? "<component>" : label;
    }

    private void drawLine(Graphics graphics, int x1, int y1, int x2, int y2)
    {
        graphics.setForegroundColor(ColorConstants.lightGray);
        graphics.drawLine(x1, y1, x2, y2);
        graphics.setForegroundColor(ColorConstants.gray);
    }

    private org.eclipse.swt.graphics.Color background(EJDevPreviewKind kind)
    {
        if (!model.isPaintBorder() && !model.isPaintContainerTitle())
        {
            return ColorConstants.white;
        }
        switch (kind)
        {
            case FORM_CONTAINER:
            case CANVAS:
            case GROUP:
            case BLOCK:
            case DRAWER:
            case STACKED:
                return ColorConstants.listBackground;
            case APP_COMPONENT:
            case MENU_TREE:
            case TOOLBAR:
            case STATUS_BAR:
            case BANNER:
                return appComponentBackground();
            case INSERT_SCREEN:
            case UPDATE_SCREEN:
            case QUERY_SCREEN:
                return ColorConstants.buttonLightest;
            case UNKNOWN:
                return ColorConstants.tooltipBackground;
            default:
                return ColorConstants.white;
        }
    }

    private Color appComponentBackground()
    {
        if (appComponentBackground == null || appComponentBackground.isDisposed())
        {
            appComponentBackground = new Color(Display.getDefault(), new RGB(255, 170, 170));
        }
        return appComponentBackground;
    }
}
