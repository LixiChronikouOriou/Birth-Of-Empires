package com.lastquestionsoft.lastquestion.constants;

public enum GalaxyShapes {
	IRREGULAR(""),
	ELLIPTIC("elliptic"),
	SPIRAL("spiral"),
	RING("ring"),
	LENTICULAR("lenticular"),
	ISLANDS("islands");

	private String image;
	private GalaxyShapes(String image) {
		this.image = image;
	}
	public String getName() {
		if(image.equals(""))
			return "irregular";
		else
			return image;
	}
	public String getImage() {
		return image;
	}
}
