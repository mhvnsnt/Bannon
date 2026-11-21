using Cpp2IlInjected;
using GB.UI.Menu;
using UnityEngine;
using UnityEngine.UI;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004AD")]
public class CostumeSaveUI : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001876")]
	public CostumeCustomization CostumeCustomization;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001877")]
	public MenuNotification MenuNotification;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001878")]
	public GameObject SaveListContainer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001879")]
	public SaveSelection SaveSelection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400187A")]
	public GameObject CostumePartsButtonsGO;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400187B")]
	public GameObject ButtonsContainer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400187C")]
	public Button SaveButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400187D")]
	public Button SaveSelectionButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400187E")]
	public EnterCloudCodeUI EnterCloudCodeUi;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400187F")]
	public ConfermationModal ConfermationPreFab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001880")]
	public ControllerButtons[] ControllerButtons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001881")]
	private bool _saveEdited;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4001882")]
	private int? _saveIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001883")]
	private Button _lastButtonPressed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001884")]
	public CostumeUISaveLoad CostumeUiSaveLoad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001885")]
	[SerializeField]
	private MenuController _MC;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001886")]
	[SerializeField]
	private BaseMenuScreen _Prompt;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001887")]
	[SerializeField]
	private VoiceBubble _voiceBubble;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001888")]
	private CostumeSaveEntry _costumeCache;

	[Cpp2IlInjected.Token(Token = "0x17000228")]
	public bool NeedsSave
	{
		[Cpp2IlInjected.Token(Token = "0x6001A33")]
		[Cpp2IlInjected.Address(RVA = "0x4E4ED0", Offset = "0x4E3ED0", VA = "0x1804E4ED0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001A32")]
	[Cpp2IlInjected.Address(RVA = "0x4E4EC0", Offset = "0x4E3EC0", VA = "0x1804E4EC0")]
	public int? SaveIndex()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001A34")]
	[Cpp2IlInjected.Address(RVA = "0x4E4F30", Offset = "0x4E3F30", VA = "0x1804E4F30")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A35")]
	[Cpp2IlInjected.Address(RVA = "0x4E50F0", Offset = "0x4E40F0", VA = "0x1804E50F0")]
	private void OnCostumeChanged()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A36")]
	[Cpp2IlInjected.Address(RVA = "0x4E50F0", Offset = "0x4E40F0", VA = "0x1804E50F0")]
	public void SaveEdited()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A37")]
	[Cpp2IlInjected.Address(RVA = "0x4E5100", Offset = "0x4E4100", VA = "0x1804E5100")]
	public void ActivateSave(int? index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A38")]
	[Cpp2IlInjected.Address(RVA = "0x4E5150", Offset = "0x4E4150", VA = "0x1804E5150")]
	public void SetLastButtonPressed(Button lastButtonPressed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A39")]
	[Cpp2IlInjected.Address(RVA = "0x4E5160", Offset = "0x4E4160", VA = "0x1804E5160")]
	public void Confirm(ConfermationModal.Callback callback, string title, string body = "")
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A3A")]
	[Cpp2IlInjected.Address(RVA = "0x4E53C0", Offset = "0x4E43C0", VA = "0x1804E53C0")]
	public void BackAction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A3B")]
	[Cpp2IlInjected.Address(RVA = "0x4E5430", Offset = "0x4E4430", VA = "0x1804E5430")]
	public void SaveAction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A3C")]
	[Cpp2IlInjected.Address(RVA = "0x4E56B0", Offset = "0x4E46B0", VA = "0x1804E56B0")]
	public void AddSave()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A3D")]
	[Cpp2IlInjected.Address(RVA = "0x4E5790", Offset = "0x4E4790", VA = "0x1804E5790")]
	public void CheckForModifications()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A3E")]
	[Cpp2IlInjected.Address(RVA = "0x4E5820", Offset = "0x4E4820", VA = "0x1804E5820")]
	public void DeleteSave()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A3F")]
	[Cpp2IlInjected.Address(RVA = "0x4E5940", Offset = "0x4E4940", VA = "0x1804E5940")]
	public void ConfirmDelete(bool accept)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A40")]
	[Cpp2IlInjected.Address(RVA = "0x4E59B0", Offset = "0x4E49B0", VA = "0x1804E59B0", Slot = "4")]
	public virtual void DeleteSaveConfirmed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A41")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public CostumeSaveUI()
	{
	}
}
