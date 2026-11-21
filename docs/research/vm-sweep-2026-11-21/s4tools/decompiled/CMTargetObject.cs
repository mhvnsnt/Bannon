using Cpp2IlInjected;
using Femur;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000DA")]
public class CMTargetObject : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400031A")]
	[HideInInspector]
	public Actor Actor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400031B")]
	public Transform _ToTrack;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400031C")]
	private Vector3 _Velocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x400031D")]
	private Vector3 _MoveToPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400031E")]
	[SerializeField]
	private float _SmoothTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x400031F")]
	[SerializeField]
	private float _DeadZone;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000320")]
	[SerializeField]
	private float _ScoreScreenSmoothTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000321")]
	[SerializeField]
	private float _ScoreScreenDeadZone;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000322")]
	private float _smoothTimeToUse;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000323")]
	private float _deadZoneToUse;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000324")]
	public float nonhumanWeighting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000325")]
	public float nonhumanRadius;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000326")]
	private CMTrackedObject _trackedObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000327")]
	[HideInInspector]
	public bool UpdateTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x69")]
	[Cpp2IlInjected.Token(Token = "0x4000328")]
	[SerializeField]
	private bool _onlyEnabled;

	[Cpp2IlInjected.FieldOffset(Offset = "0x6A")]
	[Cpp2IlInjected.Token(Token = "0x4000329")]
	private bool _coinScreenShowing;

	[Cpp2IlInjected.Token(Token = "0x17000060")]
	private CMTrackedObject TrackedObject
	{
		[Cpp2IlInjected.Token(Token = "0x600045A")]
		[Cpp2IlInjected.Address(RVA = "0x535D00", Offset = "0x534D00", VA = "0x180535D00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600045B")]
	[Cpp2IlInjected.Address(RVA = "0x536620", Offset = "0x535620", VA = "0x180536620")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600045C")]
	[Cpp2IlInjected.Address(RVA = "0x536810", Offset = "0x535810", VA = "0x180536810")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600045D")]
	[Cpp2IlInjected.Address(RVA = "0x536AA0", Offset = "0x535AA0", VA = "0x180536AA0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600045E")]
	[Cpp2IlInjected.Address(RVA = "0x536D10", Offset = "0x535D10", VA = "0x180536D10")]
	private void OnCoinScreenShow()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600045F")]
	[Cpp2IlInjected.Address(RVA = "0x536D30", Offset = "0x535D30", VA = "0x180536D30")]
	private void OnCoinScreenHide()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000460")]
	[Cpp2IlInjected.Address(RVA = "0x536D50", Offset = "0x535D50", VA = "0x180536D50")]
	private void Actor_OnGangIDUpdated(int newID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000461")]
	[Cpp2IlInjected.Address(RVA = "0x536DB0", Offset = "0x535DB0", VA = "0x180536DB0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000462")]
	[Cpp2IlInjected.Address(RVA = "0x5373C0", Offset = "0x5363C0", VA = "0x1805373C0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000463")]
	[Cpp2IlInjected.Address(RVA = "0x5376D0", Offset = "0x5366D0", VA = "0x1805376D0")]
	public CMTargetObject()
	{
	}
}
