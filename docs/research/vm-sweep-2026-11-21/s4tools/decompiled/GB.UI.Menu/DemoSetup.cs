using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Config;
using UnityEngine;
using UnityEngine.Events;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x2000724")]
public class DemoSetup : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000725")]
	private class PlayerInfo
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002483")]
		public bool active;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x4002484")]
		public int playerID;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002485")]
		public int forceColourIndex;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
		[Cpp2IlInjected.Token(Token = "0x4002486")]
		public int costumeIndex;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002487")]
		public bool forceCostume;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002488")]
		public string forceCostumePreset;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4002489")]
		public List<ushort> forceCostumePartIds;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x400248A")]
		public bool forceCostumePartIdsColours;

		[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
		[Cpp2IlInjected.Token(Token = "0x400248B")]
		public int forceTeam;

		[Cpp2IlInjected.Token(Token = "0x6002BA6")]
		[Cpp2IlInjected.Address(RVA = "0x659F70", Offset = "0x658F70", VA = "0x180659F70")]
		public PlayerInfo()
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000726")]
	private class DemoSetupExporter
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400248C")]
		public bool customStart;

		[Cpp2IlInjected.FieldOffset(Offset = "0x11")]
		[Cpp2IlInjected.Token(Token = "0x400248D")]
		public bool editColours;

		[Cpp2IlInjected.FieldOffset(Offset = "0x12")]
		[Cpp2IlInjected.Token(Token = "0x400248E")]
		public bool editTeams;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x400248F")]
		public int totalTeams;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002490")]
		public List<PlayerInfo> players;

		[Cpp2IlInjected.Token(Token = "0x6002BA7")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public DemoSetupExporter()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002477")]
	private bool _starting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x19")]
	[Cpp2IlInjected.Token(Token = "0x4002478")]
	[SerializeField]
	private bool _customeSetup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A")]
	[Cpp2IlInjected.Token(Token = "0x4002479")]
	[SerializeField]
	private bool _editColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B")]
	[Cpp2IlInjected.Token(Token = "0x400247A")]
	[SerializeField]
	private bool _editTeams;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400247B")]
	[SerializeField]
	private int _maxTeams;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400247C")]
	[SerializeField]
	private UnityEvent _customeStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400247D")]
	[SerializeField]
	private UnityEvent _nonecustomeStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400247E")]
	[SerializeField]
	private UnityEvent _bigStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400247F")]
	[SerializeField]
	public byte[] key;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002480")]
	[SerializeField]
	public byte[] exp;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002481")]
	[SerializeField]
	private RotationConfig selectedConfig;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002482")]
	[SerializeField]
	private List<PlayerInfo> players;

	[Cpp2IlInjected.Token(Token = "0x17000477")]
	public bool Starting
	{
		[Cpp2IlInjected.Token(Token = "0x6002B94")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000478")]
	public bool CustomeSetup
	{
		[Cpp2IlInjected.Token(Token = "0x6002B95")]
		[Cpp2IlInjected.Address(RVA = "0x375BE0", Offset = "0x374BE0", VA = "0x180375BE0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002B96")]
	[Cpp2IlInjected.Address(RVA = "0x6583A0", Offset = "0x6573A0", VA = "0x1806583A0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B97")]
	[Cpp2IlInjected.Address(RVA = "0x6583B0", Offset = "0x6573B0", VA = "0x1806583B0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B98")]
	[Cpp2IlInjected.Address(RVA = "0x658560", Offset = "0x657560", VA = "0x180658560")]
	public void CheckForOverrides()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B99")]
	[Cpp2IlInjected.Address(RVA = "0x658950", Offset = "0x657950", VA = "0x180658950")]
	private byte[] CheckEcrypt(byte[] data)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002B9A")]
	[Cpp2IlInjected.Address(RVA = "0x658A70", Offset = "0x657A70", VA = "0x180658A70")]
	private byte[] CheckDecrypt(byte[] data)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002B9B")]
	[Cpp2IlInjected.Address(RVA = "0x658B90", Offset = "0x657B90", VA = "0x180658B90")]
	public void StartDemoLogic(bool forceStart)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B9C")]
	[Cpp2IlInjected.Address(RVA = "0x658CA0", Offset = "0x657CA0", VA = "0x180658CA0")]
	private void SetupLoadScreen()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B9D")]
	[Cpp2IlInjected.Address(RVA = "0x658E70", Offset = "0x657E70", VA = "0x180658E70")]
	private void SetConfigOnGameManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B9E")]
	[Cpp2IlInjected.Address(RVA = "0x658F00", Offset = "0x657F00", VA = "0x180658F00")]
	private void ApplyPlayerTracker()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B9F")]
	[Cpp2IlInjected.Address(RVA = "0x659360", Offset = "0x658360", VA = "0x180659360")]
	private void SetupNetmemberContext()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BA0")]
	[Cpp2IlInjected.Address(RVA = "0x6599D0", Offset = "0x6589D0", VA = "0x1806599D0")]
	public void StartDemo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BA1")]
	[Cpp2IlInjected.Address(RVA = "0x659C80", Offset = "0x658C80", VA = "0x180659C80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002BA2")]
	[Cpp2IlInjected.Address(RVA = "0x659D60", Offset = "0x658D60", VA = "0x180659D60")]
	public bool CanJoin(int id)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002BA3")]
	[Cpp2IlInjected.Address(RVA = "0x659DE0", Offset = "0x658DE0", VA = "0x180659DE0")]
	public bool CanChangeColour(int id)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002BA4")]
	[Cpp2IlInjected.Address(RVA = "0x659E80", Offset = "0x658E80", VA = "0x180659E80")]
	public bool CanChangeTeam(int id)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002BA5")]
	[Cpp2IlInjected.Address(RVA = "0x659F20", Offset = "0x658F20", VA = "0x180659F20")]
	public DemoSetup()
	{
	}
}
