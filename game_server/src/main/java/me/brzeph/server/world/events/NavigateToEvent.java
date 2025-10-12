package me.brzeph.server.world.events;

import com.jme3.app.state.BaseAppState;

public record NavigateToEvent(Class<? extends BaseAppState> stateType) {}
