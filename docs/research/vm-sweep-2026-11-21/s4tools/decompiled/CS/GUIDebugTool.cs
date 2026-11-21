using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace CS;

[Cpp2IlInjected.Token(Token = "0x20004E4")]
public class GUIDebugTool : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4001977")]
	private static int counter;

	[Cpp2IlInjected.Token(Token = "0x4001978")]
	private static float freeChecker;

	[Cpp2IlInjected.Token(Token = "0x4001979")]
	private static Dictionary<string, object> _values;

	[Cpp2IlInjected.Token(Token = "0x400197A")]
	private static List<string> logs;

	[Cpp2IlInjected.Token(Token = "0x400197B")]
	public static Action OnGUIAddition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400197C")]
	private Vector2 _pos;

	[Cpp2IlInjected.Token(Token = "0x6001B98")]
	[Cpp2IlInjected.Address(RVA = "0x501710", Offset = "0x500710", VA = "0x180501710")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B99")]
	[Cpp2IlInjected.Address(RVA = "0x501770", Offset = "0x500770", VA = "0x180501770")]
	public static void Increase()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B9A")]
	[Cpp2IlInjected.Address(RVA = "0x5017D0", Offset = "0x5007D0", VA = "0x1805017D0")]
	public static void Set(string key, object value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B9B")]
	[Cpp2IlInjected.Address(RVA = "0x501990", Offset = "0x500990", VA = "0x180501990")]
	public static void SetMark(string key)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B9C")]
	[Cpp2IlInjected.Address(RVA = "0x501C10", Offset = "0x500C10", VA = "0x180501C10")]
	public static void Log(string value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B9D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B9E")]
	[Cpp2IlInjected.Address(RVA = "0x501D40", Offset = "0x500D40", VA = "0x180501D40")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B9F")]
	[Cpp2IlInjected.Address(RVA = "0x501E70", Offset = "0x500E70", VA = "0x180501E70")]
	private void Application_logMessageReceived(string condition, string stackTrace, LogType type)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BA0")]
	[Cpp2IlInjected.Address(RVA = "0x501F70", Offset = "0x500F70", VA = "0x180501F70")]
	private void OnGUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BA1")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public GUIDebugTool()
	{
	}
}
