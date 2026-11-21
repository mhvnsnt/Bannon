using CS.CorePlatform;
using Cpp2IlInjected;
using Femur;
using GB.Networking.Objects;
using GB.Platform.UI;
using TMPro;
using UnityEngine;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x20001A3")]
public class NameBarHandler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x40006A9")]
	private static readonly Vector3 TOP_LEFT_DUMMY_POS;

	[Cpp2IlInjected.Token(Token = "0x40006AA")]
	private static readonly Vector3 TOP_RIGHT_DUMMY_POS;

	[Cpp2IlInjected.Token(Token = "0x40006AB")]
	private static readonly Vector3 BOTTOM_DUMMY_POS;

	[Cpp2IlInjected.Token(Token = "0x40006AC")]
	private static readonly float NAMEBAR_CRED_UPDATE_INTERVAL;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40006AD")]
	private BaseUserInfo _userInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40006AE")]
	private float updateTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40006AF")]
	[SerializeField]
	private Canvas CanvasRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40006B0")]
	[SerializeField]
	public TextMeshProUGUI CachedNameText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40006B1")]
	[SerializeField]
	public MicActiveIconHandler CachedMicIcon;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40006B2")]
	[SerializeField]
	public Image _NameBarImage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40006B3")]
	[SerializeField]
	private float _uiDeapth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x40006B4")]
	public bool ShowName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40006B5")]
	protected Actor _CachedActorRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40006B6")]
	protected NetBeast _CachedNetBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40006B7")]
	private Vector3 cachedScreenPos;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x40006B8")]
	private Vector3 cachedLocalPos;

	[Cpp2IlInjected.Token(Token = "0x170000D2")]
	public BaseUserInfo User
	{
		[Cpp2IlInjected.Token(Token = "0x600089E")]
		[Cpp2IlInjected.Address(RVA = "0x5764E0", Offset = "0x5754E0", VA = "0x1805764E0")]
		get
		{
			return default(BaseUserInfo);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000D3")]
	public bool VOIPActive
	{
		[Cpp2IlInjected.Token(Token = "0x600089F")]
		[Cpp2IlInjected.Address(RVA = "0x7377C0", Offset = "0x7367C0", VA = "0x1807377C0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60008A0")]
	[Cpp2IlInjected.Address(RVA = "0x7378D0", Offset = "0x7368D0", VA = "0x1807378D0")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A2")]
	[Cpp2IlInjected.Address(RVA = "0x737C80", Offset = "0x736C80", VA = "0x180737C80")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A3")]
	[Cpp2IlInjected.Address(RVA = "0x738050", Offset = "0x737050", VA = "0x180738050")]
	public void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A4")]
	[Cpp2IlInjected.Address(RVA = "0x738690", Offset = "0x737690", VA = "0x180738690")]
	private void UpdatePosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A5")]
	[Cpp2IlInjected.Address(RVA = "0x7393E0", Offset = "0x7383E0", VA = "0x1807393E0")]
	private Quaternion GetForwardRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x60008A6")]
	[Cpp2IlInjected.Address(RVA = "0x739630", Offset = "0x738630", VA = "0x180739630")]
	public void SetToNetBeast(NetBeast beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A7")]
	[Cpp2IlInjected.Address(RVA = "0x739780", Offset = "0x738780", VA = "0x180739780")]
	private void UpdateWithCurrentBeast()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A8")]
	[Cpp2IlInjected.Address(RVA = "0x739CD0", Offset = "0x738CD0", VA = "0x180739CD0")]
	private void UpdateBeastInfo()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008A9")]
	[Cpp2IlInjected.Address(RVA = "0x739D70", Offset = "0x738D70", VA = "0x180739D70")]
	private void UpdateColour()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008AA")]
	[Cpp2IlInjected.Address(RVA = "0x739F00", Offset = "0x738F00", VA = "0x180739F00")]
	private void UpdatePlatform(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008AB")]
	[Cpp2IlInjected.Address(RVA = "0x739F70", Offset = "0x738F70", VA = "0x180739F70")]
	private void UpdateNameTag(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008AC")]
	[Cpp2IlInjected.Address(RVA = "0x73A3D0", Offset = "0x7393D0", VA = "0x18073A3D0")]
	private void UpdateMic(NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008AD")]
	[Cpp2IlInjected.Address(RVA = "0x73A570", Offset = "0x739570", VA = "0x18073A570")]
	public void ChangeColour(Color colour)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008AE")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "4")]
	public virtual void OnActivation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008AF")]
	[Cpp2IlInjected.Address(RVA = "0x73A780", Offset = "0x739780", VA = "0x18073A780")]
	public void SetToUser(NetPlatform platform, Vector3 screenSpacePos, int controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008B0")]
	[Cpp2IlInjected.Address(RVA = "0x73AA10", Offset = "0x739A10", VA = "0x18073AA10")]
	public NameBarHandler()
	{
	}
}
