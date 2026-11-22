using System.Runtime.InteropServices;
using Costumes;
using Cpp2IlInjected;
using Femur;
using GB.Core.UI;
using GB.Input;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.InputSystem.Users;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x200019B")]
public class CostumeSelectModal : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200019C")]
	private enum SelectStatus
	{
		[Cpp2IlInjected.Token(Token = "0x4000696")]
		Unselected,
		[Cpp2IlInjected.Token(Token = "0x4000697")]
		Selecting,
		[Cpp2IlInjected.Token(Token = "0x4000698")]
		Selected
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000682")]
	[SerializeField]
	private Transform _spawnPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000683")]
	[SerializeField]
	private GameObject EnableOnActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000684")]
	[SerializeField]
	private Text CostumeNamePanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000685")]
	[SerializeField]
	private Text ColourNamePanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000686")]
	private Actor _actorCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000687")]
	private ActorCostume _costumeCache;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000688")]
	private CostumeSaveEntry _costumeSaveEntry;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000689")]
	private NetBeast _netBeastRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400068A")]
	private CostumeMultiModalHandler _parentRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400068B")]
	private InputUser _cachedPlayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x400068C")]
	private int _lastColourIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400068D")]
	[SerializeField]
	private SelectStatus _selectionStatus;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6C")]
	[Cpp2IlInjected.Token(Token = "0x400068E")]
	private int _currentCostumeIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400068F")]
	private int _currentColourIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4000690")]
	private int _controllerIDToListenFor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000691")]
	private int _lastHoriInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000692")]
	private string _cachedPref;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000693")]
	private RemappingMenuManager RemappingManagerRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000694")]
	private Coroutine _coroutineSetCostume;

	[Cpp2IlInjected.Token(Token = "0x600087D")]
	[Cpp2IlInjected.Address(RVA = "0x733810", Offset = "0x732810", VA = "0x180733810")]
	public void Initialise(int controlID = 0, [Optional] CostumeMultiModalHandler parentHandler)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600087E")]
	[Cpp2IlInjected.Address(RVA = "0x734230", Offset = "0x733230", VA = "0x180734230")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600087F")]
	[Cpp2IlInjected.Address(RVA = "0x734280", Offset = "0x733280", VA = "0x180734280")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000880")]
	[Cpp2IlInjected.Address(RVA = "0x735520", Offset = "0x734520", VA = "0x180735520")]
	private void SetColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000881")]
	[Cpp2IlInjected.Address(RVA = "0x7357E0", Offset = "0x7347E0", VA = "0x1807357E0")]
	private void SetCostume()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000882")]
	[Cpp2IlInjected.Address(RVA = "0x735A20", Offset = "0x734A20", VA = "0x180735A20")]
	public void NextCostume()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000883")]
	[Cpp2IlInjected.Address(RVA = "0x735AD0", Offset = "0x734AD0", VA = "0x180735AD0")]
	public void PreviousCostume()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000884")]
	[Cpp2IlInjected.Address(RVA = "0x735B70", Offset = "0x734B70", VA = "0x180735B70")]
	public void NextColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000885")]
	[Cpp2IlInjected.Address(RVA = "0x735BE0", Offset = "0x734BE0", VA = "0x180735BE0")]
	public void PreviousColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000886")]
	[Cpp2IlInjected.Address(RVA = "0x735C50", Offset = "0x734C50", VA = "0x180735C50")]
	public CostumeSelectModal()
	{
	}
}
