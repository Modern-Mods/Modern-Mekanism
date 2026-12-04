package mekanism.tools.client.render;

//TODO(port26): PENDIENTE: In 1.21.1 this wrapped the humanoid model of the refined glowstone armor so that it rendered at full brightness. Since 26.1
// Model#renderToBuffer is final and the light value is passed directly to the submit node by the equipment layer renderer, so there is no hook for this.
