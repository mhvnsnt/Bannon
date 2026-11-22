using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x2000749")]
public class InputMapHandler : MonoBehaviour
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200074A")]
	public class InputMap : ISerializationCallbackReceiver
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400253B")]
		public string _name;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400253C")]
		public Dictionary<int, string> _inputs;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400253D")]
		public Sprite _imageOverride;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400253E")]
		[SerializeField]
		private List<int> _inputKeys;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400253F")]
		[SerializeField]
		private List<string> _inputValues;

		[Cpp2IlInjected.Token(Token = "0x6002C6A")]
		[Cpp2IlInjected.Address(RVA = "0x6683E0", Offset = "0x6673E0", VA = "0x1806683E0", Slot = "5")]
		public void OnAfterDeserialize()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002C6B")]
		[Cpp2IlInjected.Address(RVA = "0x668550", Offset = "0x667550", VA = "0x180668550", Slot = "4")]
		public void OnBeforeSerialize()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002C6C")]
		[Cpp2IlInjected.Address(RVA = "0x6687B0", Offset = "0x6677B0", VA = "0x1806687B0")]
		public InputMap()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002535")]
	[SerializeField]
	private Transform _mapTextFieldParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002536")]
	[SerializeField]
	private Image _overrideImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002537")]
	[SerializeField]
	private List<TextReplacer> _mapTextFieldComponents;

	[Cpp2IlInjected.Token(Token = "0x4002538")]
	[SerializeField]
	private static List<string> _mapTextFieldNames;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002539")]
	[SerializeField]
	private List<InputMap> _maps;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400253A")]
	[SerializeField]
	private int _defaultMapIndex;

	[Cpp2IlInjected.Token(Token = "0x6002C64")]
	[Cpp2IlInjected.Address(RVA = "0x667B90", Offset = "0x666B90", VA = "0x180667B90")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C65")]
	[Cpp2IlInjected.Address(RVA = "0x667BA0", Offset = "0x666BA0", VA = "0x180667BA0")]
	public void LoadMap(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C66")]
	[Cpp2IlInjected.Address(RVA = "0x667F70", Offset = "0x666F70", VA = "0x180667F70")]
	[ContextMenu("Generate Map Field")]
	private void GenerateMapField()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C67")]
	[Cpp2IlInjected.Address(RVA = "0x668250", Offset = "0x667250", VA = "0x180668250")]
	public string[] GetMapFieldNames()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002C68")]
	[Cpp2IlInjected.Address(RVA = "0x6682E0", Offset = "0x6672E0", VA = "0x1806682E0")]
	public string GetCurrentFieldText(int index, bool checkLink = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002C69")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public InputMapHandler()
	{
	}
}
