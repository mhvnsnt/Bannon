using Cpp2IlInjected;
using GB.UI.Online;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.Localization.Components;
using UnityEngine.UI;

namespace GB.UI;

[Cpp2IlInjected.Token(Token = "0x20006DF")]
public class OnlineBasicSettingButtonHandler : MonoBehaviour, IMoveHandler, IEventSystemHandler
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40022D3")]
	[SerializeField]
	private BasicOnlineApplicator _gameApplicator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40022D4")]
	[SerializeField]
	private BasicOnlineApplicator.Setting _targetSetting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40022D5")]
	[SerializeField]
	private bool _changeReplacer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40022D6")]
	[SerializeField]
	private GameObject _disableParent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40022D7")]
	[SerializeField]
	protected LocalizeStringEvent _titleReplacer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40022D8")]
	[SerializeField]
	protected LocalizeStringEvent _textReplacer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40022D9")]
	[SerializeField]
	protected Text _text;

	[Cpp2IlInjected.Token(Token = "0x6002933")]
	[Cpp2IlInjected.Address(RVA = "0x622570", Offset = "0x621570", VA = "0x180622570")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002934")]
	[Cpp2IlInjected.Address(RVA = "0x622B40", Offset = "0x621B40", VA = "0x180622B40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002935")]
	[Cpp2IlInjected.Address(RVA = "0x622C40", Offset = "0x621C40", VA = "0x180622C40")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002936")]
	[Cpp2IlInjected.Address(RVA = "0x622E80", Offset = "0x621E80", VA = "0x180622E80", Slot = "5")]
	public virtual void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002937")]
	[Cpp2IlInjected.Address(RVA = "0x622EF0", Offset = "0x621EF0", VA = "0x180622EF0")]
	protected void DecrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002938")]
	[Cpp2IlInjected.Address(RVA = "0x622F30", Offset = "0x621F30", VA = "0x180622F30")]
	protected void IncrementValue()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002939")]
	[Cpp2IlInjected.Address(RVA = "0x622F70", Offset = "0x621F70", VA = "0x180622F70")]
	protected void OnUpdateSettings(BasicOnlineApplicator.Setting changed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600293A")]
	[Cpp2IlInjected.Address(RVA = "0x6231A0", Offset = "0x6221A0", VA = "0x1806231A0")]
	public void ChangeSetting(BasicOnlineApplicator.Setting target, string titleText, bool replacer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600293B")]
	[Cpp2IlInjected.Address(RVA = "0x623390", Offset = "0x622390", VA = "0x180623390")]
	public OnlineBasicSettingButtonHandler()
	{
	}
}
