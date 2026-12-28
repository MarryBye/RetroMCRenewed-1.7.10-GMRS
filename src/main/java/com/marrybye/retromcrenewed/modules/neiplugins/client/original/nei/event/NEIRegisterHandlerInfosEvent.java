package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.event;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.HandlerInfo;

import cpw.mods.fml.common.eventhandler.Event;

/** Asks for the looks of the pages. */
public class NEIRegisterHandlerInfosEvent extends Event {

    public void registerHandlerInfo(HandlerInfo info) {
        HandlerInfo.INFOS.put(info.getHandlerName(), info);
    }
}
