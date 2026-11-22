using System;
using System.Collections.Generic;
using System.Reflection;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;

namespace GB.DebugTools;

[Cpp2IlInjected.Token(Token = "0x2000803")]
public class DebugVariables : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000804")]
	public enum DebugVariableCheckMode
	{
		[Cpp2IlInjected.Token(Token = "0x40028D3")]
		None,
		[Cpp2IlInjected.Token(Token = "0x40028D4")]
		PerFrame,
		[Cpp2IlInjected.Token(Token = "0x40028D5")]
		PerSecond
	}

	[Cpp2IlInjected.Token(Token = "0x40028C6")]
	[SerializeField]
	private static DebugVariables _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40028C7")]
	[SerializeField]
	private TextMeshProUGUI _textPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40028C8")]
	[SerializeField]
	private RectTransform _groupPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40028C9")]
	[SerializeField]
	private RectTransform _textParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40028CA")]
	private List<IDebugVariable> _deleteKeys;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40028CB")]
	private float _lastPerSecondUpdateTime;

	[Cpp2IlInjected.Token(Token = "0x40028CC")]
	public static List<Type> typesWithReferenceAttributesInside;

	[Cpp2IlInjected.Token(Token = "0x40028CD")]
	public static HashSet<string> checkedPaths;

	[Cpp2IlInjected.Token(Token = "0x40028CE")]
	public static Dictionary<IDebugVariable, TextMeshProUGUI> variables;

	[Cpp2IlInjected.Token(Token = "0x40028CF")]
	public static Dictionary<string, RectTransform> groupParents;

	[Cpp2IlInjected.Token(Token = "0x40028D0")]
	public static List<IDebugVariable> perFrameUpdateVariables;

	[Cpp2IlInjected.Token(Token = "0x40028D1")]
	public static List<IDebugVariable> perSecondUpdateVariables;

	[Cpp2IlInjected.Token(Token = "0x6003142")]
	[Cpp2IlInjected.Address(RVA = "0x6E5BF0", Offset = "0x6E4BF0", VA = "0x1806E5BF0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003143")]
	[Cpp2IlInjected.Address(RVA = "0x6E5E80", Offset = "0x6E4E80", VA = "0x1806E5E80")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003144")]
	[Cpp2IlInjected.Address(RVA = "0x6E5EE0", Offset = "0x6E4EE0", VA = "0x1806E5EE0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003145")]
	[Cpp2IlInjected.Address(RVA = "0x6E6760", Offset = "0x6E5760", VA = "0x1806E6760")]
	private void SearchFields(FieldInfo[] fields, UnityEngine.Object obj, string path, HashSet<Type> types, int i = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003146")]
	[Cpp2IlInjected.Address(RVA = "0x6E6AF0", Offset = "0x6E5AF0", VA = "0x1806E6AF0")]
	private static bool HasReferenceAttributeTypeInside(FieldInfo[] fields, HashSet<Type> types, int i = 0)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003147")]
	[Cpp2IlInjected.Address(RVA = "0xB45370", Offset = "0xB44370", VA = "0x180B45370")]
	public static DebugVariable<T> SetupVariable<T>(string name, T value, string groupName = "", DebugVariableCheckMode updateMode = DebugVariableCheckMode.None)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003148")]
	[Cpp2IlInjected.Address(RVA = "0x6E6D10", Offset = "0x6E5D10", VA = "0x1806E6D10")]
	private static TextMeshProUGUI CreateText(string name, string value, string groupName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003149")]
	[Cpp2IlInjected.Address(RVA = "0x6E6F30", Offset = "0x6E5F30", VA = "0x1806E6F30")]
	private static void UpdateText(IDebugVariable variable)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600314A")]
	[Cpp2IlInjected.Address(RVA = "0x6E7100", Offset = "0x6E6100", VA = "0x1806E7100")]
	private static void DisplayText(TextMeshProUGUI text, string name, string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600314B")]
	[Cpp2IlInjected.Address(RVA = "0x6E71D0", Offset = "0x6E61D0", VA = "0x1806E71D0")]
	public static void SubscribeToUpdate(IDebugVariable variable, DebugVariableCheckMode mode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600314C")]
	[Cpp2IlInjected.Address(RVA = "0x6E72C0", Offset = "0x6E62C0", VA = "0x1806E72C0")]
	private static RectTransform GetGroup(string groupName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600314D")]
	[Cpp2IlInjected.Address(RVA = "0x6E74E0", Offset = "0x6E64E0", VA = "0x1806E74E0")]
	public DebugVariables()
	{
	}
}
