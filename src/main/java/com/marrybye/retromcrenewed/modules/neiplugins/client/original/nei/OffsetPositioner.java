package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.ArrayList;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IStackPositioner;

public class OffsetPositioner implements IStackPositioner {

    public int offsetx;
    public int offsety;

    public OffsetPositioner(int x, int y) {
        this.offsetx = x;
        this.offsety = y;
    }

    @Override
    public ArrayList<PositionedStack> positionStacks(ArrayList<PositionedStack> stacks) {
        for (PositionedStack stack : stacks) if (stack != null) {
            stack.relx += this.offsetx;
            stack.rely += this.offsety;
        }
        return stacks;
    }
}
