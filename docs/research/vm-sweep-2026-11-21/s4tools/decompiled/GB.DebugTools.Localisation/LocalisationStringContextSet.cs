using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.DebugTools.Localisation;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000811")]
[CreateAssetMenu(menuName = "Test")]
public class LocalisationStringContextSet : ScriptableObject
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028FA")]
	public string _testSceneName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40028FB")]
	public GameObject localisationTesting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40028FC")]
	public bool _hideUnused;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40028FD")]
	public List<LocalisationStringContext> contexts;

	[Cpp2IlInjected.Token(Token = "0x6003182")]
	[Cpp2IlInjected.Address(RVA = "0x6E9E60", Offset = "0x6E8E60", VA = "0x1806E9E60")]
	public List<LocalisationStringContext> GetAllUsedContexts()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003183")]
	[Cpp2IlInjected.Address(RVA = "0x6E9F60", Offset = "0x6E8F60", VA = "0x1806E9F60")]
	public bool FindContext(string key, [Out] int index)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003184")]
	[Cpp2IlInjected.Address(RVA = "0x6EA1D0", Offset = "0x6E91D0", VA = "0x1806EA1D0")]
	public LocalisationStringContextSet()
	{
	}
}
