using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004D4")]
[Obsolete("No longer used. Previously was an unused member on CostumeCustomisation", true)]
public class MaterialsColorChanger
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001931")]
	private List<MaterialColorChanger> _materialsColorChanger;

	[Cpp2IlInjected.Token(Token = "0x17000245")]
	public List<MaterialColorChanger> MaterialsColorChangerList
	{
		[Cpp2IlInjected.Token(Token = "0x6001B3A")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001B34")]
	[Cpp2IlInjected.Address(RVA = "0x4F29D0", Offset = "0x4F19D0", VA = "0x1804F29D0")]
	public MaterialsColorChanger()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B35")]
	[Cpp2IlInjected.Address(RVA = "0x4F2A40", Offset = "0x4F1A40", VA = "0x1804F2A40")]
	public MaterialsColorChanger(List<MaterialColorChanger> materialColorChangers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B36")]
	[Cpp2IlInjected.Address(RVA = "0x4F2AB0", Offset = "0x4F1AB0", VA = "0x1804F2AB0")]
	public MaterialsColorChanger(List<Material> materials)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B37")]
	[Cpp2IlInjected.Address(RVA = "0x4F2D30", Offset = "0x4F1D30", VA = "0x1804F2D30")]
	public MaterialsColorChanger(string partialMatName, List<GameObject> gameObjects)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B38")]
	[Cpp2IlInjected.Address(RVA = "0x4F2DD0", Offset = "0x4F1DD0", VA = "0x1804F2DD0")]
	public void AddMaterialsFromGameObjects(string partialMatName, List<GameObject> gameObjects)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B39")]
	[Cpp2IlInjected.Address(RVA = "0x4F2F90", Offset = "0x4F1F90", VA = "0x1804F2F90")]
	public void AddMaterialsFromGameObjects(string partialMatName, GameObject go, MaterialsFromGos materialsFromGos)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B3B")]
	[Cpp2IlInjected.Address(RVA = "0x4F3230", Offset = "0x4F2230", VA = "0x1804F3230")]
	public void SetMaterialsColor(Color color)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B3C")]
	[Cpp2IlInjected.Address(RVA = "0x4F33E0", Offset = "0x4F23E0", VA = "0x1804F33E0")]
	public void PreviousMaterialsColor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B3D")]
	[Cpp2IlInjected.Address(RVA = "0x4F3570", Offset = "0x4F2570", VA = "0x1804F3570")]
	public void RevertDefaultMaterialsColor()
	{
	}
}
