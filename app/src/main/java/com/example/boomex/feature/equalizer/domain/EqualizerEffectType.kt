package com.example.boomex.feature.equalizer.domain

enum class EqualizerEffectType(
	var band1: Short,
	var band2: Short,
	var band3: Short,
	var band4: Short,
	var band5: Short
) {
	Flat(0,0,0,0,0),
	Classic(800, 400, 0, -400, -800,),
	Electronic(1200, 0,0, 0, 0,),
	Hiphop(1400,900,-200,300,800),
	Jazz(600,400,800,400,600),
	Pop(900,400,-300,500,1000),
	Rock(800,400,-500,-200,800),
	Soft(500,300,200,-300,-600),
	Bassboost(1500,1000,-400,-600,-400),
	Metal(1000,400,-800,200,1200),
	RnB(1100,600,200,400,700),
	Dance(1200,700,-300,600,900),
	Custom(-1,-1,-1,-1,-1);

	fun update(
		band1: Short,
		band2: Short,
		band3: Short,
		band4: Short,
		band5: Short
	){
		this.band1 = band1
		this.band2 = band2
		this.band3 = band3
		this.band4 = band4
		this.band5 = band5
	}
}