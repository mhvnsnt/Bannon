using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.CoinScreen;

[Cpp2IlInjected.Token(Token = "0x2000711")]
public class CoinScreenHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40023F2")]
	[SerializeField]
	private RectTransform EntryFieldParentRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40023F3")]
	[SerializeField]
	private AudioClip InflateAudioClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40023F4")]
	[SerializeField]
	private AudioClip PopAudioClip;

	[Cpp2IlInjected.Token(Token = "0x40023F5")]
	public static Action OnCoinScreenShow;

	[Cpp2IlInjected.Token(Token = "0x40023F6")]
	public static Action OnCoinScreenHide;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40023F7")]
	private float prevSFXVolume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40023F8")]
	private float prevVocalVolume;

	[Cpp2IlInjected.Token(Token = "0x40023F9")]
	private static GameObject _coinScreenEntry;

	[Cpp2IlInjected.Token(Token = "0x40023FA")]
	private const string COIN_SCREEN_SCORE_ENTRY_PATH = "CoinScreen/CoinScreenEntry";

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40023FB")]
	private int _cachedMaxScore;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40023FC")]
	private bool _coinScreenActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40023FD")]
	private List<CoinScreenScorerEntry> _spawnedEntries;

	[Cpp2IlInjected.Token(Token = "0x17000463")]
	private static GameObject CoinScreenEntry
	{
		[Cpp2IlInjected.Token(Token = "0x6002B08")]
		[Cpp2IlInjected.Address(RVA = "0x64A0F0", Offset = "0x6490F0", VA = "0x18064A0F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000464")]
	public bool CoinScreenActive
	{
		[Cpp2IlInjected.Token(Token = "0x6002B09")]
		[Cpp2IlInjected.Address(RVA = "0x64A270", Offset = "0x649270", VA = "0x18064A270")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002B07")]
	[Cpp2IlInjected.Address(RVA = "0x64A0A0", Offset = "0x6490A0", VA = "0x18064A0A0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B0A")]
	[Cpp2IlInjected.Address(RVA = "0x64A280", Offset = "0x649280", VA = "0x18064A280")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B0B")]
	[Cpp2IlInjected.Address(RVA = "0x64A410", Offset = "0x649410", VA = "0x18064A410")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B0C")]
	[Cpp2IlInjected.Address(RVA = "0x64A510", Offset = "0x649510", VA = "0x18064A510")]
	private void VolumeSettingsChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B0D")]
	[Cpp2IlInjected.Address(RVA = "0x64A580", Offset = "0x649580", VA = "0x18064A580")]
	public void Setup(int maxScore, Color[] scorers, int[] startScores)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B0E")]
	[Cpp2IlInjected.Address(RVA = "0x64AB90", Offset = "0x649B90", VA = "0x18064AB90")]
	public void AppendSetup(int maxScore, Color[] allScorers, int startScore = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B0F")]
	[Cpp2IlInjected.Address(RVA = "0x64B970", Offset = "0x64A970", VA = "0x18064B970")]
	public void UpdateHandler(ScoreSimplifier[] scores)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B10")]
	[Cpp2IlInjected.Address(RVA = "0x64BC00", Offset = "0x64AC00", VA = "0x18064BC00")]
	private void ClearSpawnedEntries()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B11")]
	[Cpp2IlInjected.Address(RVA = "0x64BEE0", Offset = "0x64AEE0", VA = "0x18064BEE0")]
	public void Show()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B12")]
	[Cpp2IlInjected.Address(RVA = "0x64BFD0", Offset = "0x64AFD0", VA = "0x18064BFD0")]
	public void Hide()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B13")]
	[Cpp2IlInjected.Address(RVA = "0x64C0C0", Offset = "0x64B0C0", VA = "0x18064C0C0")]
	public CoinScreenHandler()
	{
	}
}
