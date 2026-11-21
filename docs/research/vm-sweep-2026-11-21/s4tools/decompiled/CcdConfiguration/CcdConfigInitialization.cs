using System;
using Cpp2IlInjected;
using UnityEngine.ResourceManagement;
using UnityEngine.ResourceManagement.AsyncOperations;
using UnityEngine.ResourceManagement.Util;

namespace CcdConfiguration;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200037E")]
public class CcdConfigInitialization : IInitializableObject
{
	[Cpp2IlInjected.Token(Token = "0x200037F")]
	private class CcdConfigInitializeOperation : AsyncOperationBase<bool>
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
		[Cpp2IlInjected.Token(Token = "0x4001448")]
		public string SerializedData;

		[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
		[Cpp2IlInjected.Token(Token = "0x4001449")]
		private bool _hasExecuted;

		[Cpp2IlInjected.Token(Token = "0x6001294")]
		[Cpp2IlInjected.Address(RVA = "0x47F6E0", Offset = "0x47E6E0", VA = "0x18047F6E0", Slot = "33")]
		protected override bool InvokeWaitForCompletion()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001295")]
		[Cpp2IlInjected.Address(RVA = "0x47F710", Offset = "0x47E710", VA = "0x18047F710", Slot = "28")]
		protected override void Execute()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001296")]
		[Cpp2IlInjected.Address(RVA = "0x47F7A0", Offset = "0x47E7A0", VA = "0x18047F7A0")]
		public CcdConfigInitializeOperation()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600128D")]
	[Cpp2IlInjected.Address(RVA = "0x47EED0", Offset = "0x47DED0", VA = "0x18047EED0", Slot = "4")]
	public bool Initialize(string id, string serializedData)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600128E")]
	[Cpp2IlInjected.Address(RVA = "0x47EEE0", Offset = "0x47DEE0", VA = "0x18047EEE0", Slot = "5")]
	public AsyncOperationHandle<bool> InitializeAsync(ResourceManager rm, string id, string serializedData)
	{
		return default(AsyncOperationHandle<bool>);
	}

	[Cpp2IlInjected.Token(Token = "0x600128F")]
	[Cpp2IlInjected.Address(RVA = "0x47F010", Offset = "0x47E010", VA = "0x18047F010")]
	public static bool DoInitialization(string serializedData)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001290")]
	[Cpp2IlInjected.Address(RVA = "0x47F270", Offset = "0x47E270", VA = "0x18047F270")]
	private static void ProcessSerializedData(string serializedData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001291")]
	[Cpp2IlInjected.Address(RVA = "0x47F340", Offset = "0x47E340", VA = "0x18047F340")]
	private static void ProcessCommandlineArgs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001292")]
	[Cpp2IlInjected.Address(RVA = "0x47F580", Offset = "0x47E580", VA = "0x18047F580")]
	private static void AddWebRequestOverride(string authToken)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001293")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public CcdConfigInitialization()
	{
	}
}
