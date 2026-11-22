using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

[Cpp2IlInjected.Token(Token = "0x2000171")]
public class InteractableObjectManager : MonoSingleton<InteractableObjectManager>
{
	[Cpp2IlInjected.Token(Token = "0x2000172")]
	public enum InteractableObjectSearchType
	{
		[Cpp2IlInjected.Token(Token = "0x40005EB")]
		ActorTarget,
		[Cpp2IlInjected.Token(Token = "0x40005EC")]
		Actors,
		[Cpp2IlInjected.Token(Token = "0x40005ED")]
		CritterTarget,
		[Cpp2IlInjected.Token(Token = "0x40005EE")]
		TentacleTarget,
		[Cpp2IlInjected.Token(Token = "0x40005EF")]
		Grabbable,
		[Cpp2IlInjected.Token(Token = "0x40005F0")]
		DamageDealing,
		[Cpp2IlInjected.Token(Token = "0x40005F1")]
		BirdActors,
		[Cpp2IlInjected.Token(Token = "0x40005F2")]
		SharkActors,
		[Cpp2IlInjected.Token(Token = "0x40005F3")]
		FishActors,
		[Cpp2IlInjected.Token(Token = "0x40005F4")]
		RatActors
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40005DE")]
	[SerializeField]
	private List<InteractableObjectData> _allInteractableObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40005DF")]
	[SerializeField]
	private List<InteractableObjectData> _targetsForActors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40005E0")]
	[SerializeField]
	private Dictionary<InteractableObject.Priority, List<InteractableObjectData>> _targetsForActorsPriority;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40005E1")]
	[SerializeField]
	private List<InteractableObjectData> _actors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40005E2")]
	[SerializeField]
	private List<InteractableObjectData> _targetsForCritters;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40005E3")]
	[SerializeField]
	private List<InteractableObjectData> _targetsForTentacles;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40005E4")]
	[SerializeField]
	private List<InteractableObjectData> _grabbableObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40005E5")]
	[SerializeField]
	private List<InteractableObjectData> _damageDealingObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40005E6")]
	[SerializeField]
	private List<InteractableObjectData> _birdActors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40005E7")]
	[SerializeField]
	private List<InteractableObjectData> _ratActors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x40005E8")]
	[SerializeField]
	private List<InteractableObjectData> _sharkActors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40005E9")]
	[SerializeField]
	private List<InteractableObjectData> _fishActors;

	[Cpp2IlInjected.Token(Token = "0x170000BE")]
	public List<InteractableObjectData> AllInteractableObjects
	{
		[Cpp2IlInjected.Token(Token = "0x60007C7")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000BF")]
	public List<InteractableObjectData> TargetsForActors
	{
		[Cpp2IlInjected.Token(Token = "0x60007C8")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DC0", Offset = "0x3D4DC0", VA = "0x1803D5DC0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C0")]
	public Dictionary<InteractableObject.Priority, List<InteractableObjectData>> TargetsForActorsPriority
	{
		[Cpp2IlInjected.Token(Token = "0x60007C9")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C1")]
	public List<InteractableObjectData> Actors
	{
		[Cpp2IlInjected.Token(Token = "0x60007CA")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C2")]
	public List<InteractableObjectData> TargetsForCritters
	{
		[Cpp2IlInjected.Token(Token = "0x60007CB")]
		[Cpp2IlInjected.Address(RVA = "0x4B6AD0", Offset = "0x4B5AD0", VA = "0x1804B6AD0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C3")]
	public List<InteractableObjectData> TargetsForTentacless
	{
		[Cpp2IlInjected.Token(Token = "0x60007CC")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C4")]
	public List<InteractableObjectData> GrabbableObjects
	{
		[Cpp2IlInjected.Token(Token = "0x60007CD")]
		[Cpp2IlInjected.Address(RVA = "0x4B0040", Offset = "0x4AF040", VA = "0x1804B0040")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C5")]
	public List<InteractableObjectData> DamageDealingObjects
	{
		[Cpp2IlInjected.Token(Token = "0x60007CE")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3C0", Offset = "0x4EE3C0", VA = "0x1804EF3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C6")]
	public List<InteractableObjectData> BirdActors
	{
		[Cpp2IlInjected.Token(Token = "0x60007CF")]
		[Cpp2IlInjected.Address(RVA = "0x4EF3D0", Offset = "0x4EE3D0", VA = "0x1804EF3D0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C7")]
	public List<InteractableObjectData> RatsActors
	{
		[Cpp2IlInjected.Token(Token = "0x60007D0")]
		[Cpp2IlInjected.Address(RVA = "0x5772C0", Offset = "0x5762C0", VA = "0x1805772C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C8")]
	public List<InteractableObjectData> SharkActors
	{
		[Cpp2IlInjected.Token(Token = "0x60007D1")]
		[Cpp2IlInjected.Address(RVA = "0x517F00", Offset = "0x516F00", VA = "0x180517F00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170000C9")]
	public List<InteractableObjectData> FishActors
	{
		[Cpp2IlInjected.Token(Token = "0x60007D2")]
		[Cpp2IlInjected.Address(RVA = "0x517F10", Offset = "0x516F10", VA = "0x180517F10")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60007D3")]
	[Cpp2IlInjected.Address(RVA = "0x725F70", Offset = "0x724F70", VA = "0x180725F70")]
	public InteractableObjectData GetInteractableObjectFromTransform(Transform t, InteractableObjectSearchType searchType)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60007D4")]
	[Cpp2IlInjected.Address(RVA = "0x726D70", Offset = "0x725D70", VA = "0x180726D70")]
	private void GetClosestEntryInList([Out] InteractableObjectData closestObj, List<InteractableObjectData> listToCheck, float searchDistance, bool useCollider = true, [Optional] Vector3 searchOrigin)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007D5")]
	[Cpp2IlInjected.Address(RVA = "0x727340", Offset = "0x726340", VA = "0x180727340")]
	private void GetRandomEntryFromListWithinRange([Out] InteractableObjectData randomObj, List<InteractableObjectData> listToCheck, Vector3 searchOrigin, float searchDistance, bool useCollider = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007D6")]
	[Cpp2IlInjected.Address(RVA = "0x727A20", Offset = "0x726A20", VA = "0x180727A20")]
	public static void DirtyDistanceCheck([Out] float distance, Vector3 targetPos, bool useCollider = true, [Optional] Collider col, [Optional] Vector3 searchOrigin)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007D7")]
	[Cpp2IlInjected.Address(RVA = "0x727B40", Offset = "0x726B40", VA = "0x180727B40")]
	public void GetRandomInteractableObjectWithinSetDistance([Out] InteractableObjectData randomObj, float searchDistance, InteractableObjectSearchType searchType, bool useCollider = true, [Optional] Vector3 searchOrigin)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007D8")]
	[Cpp2IlInjected.Address(RVA = "0x727E10", Offset = "0x726E10", VA = "0x180727E10")]
	public void GetClosestInteractableObjectAndPointInWorldSpace([Out] InteractableObjectData closestObj, float searchDistance, InteractableObjectSearchType searchType, bool useCollider = true, [Optional] Vector3 searchOrigin)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007D9")]
	[Cpp2IlInjected.Address(RVA = "0x7280F0", Offset = "0x7270F0", VA = "0x1807280F0")]
	public List<InteractableObjectData> GetInteractableObjectsWithPriority(InteractableObject.Priority priority)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60007DA")]
	[Cpp2IlInjected.Address(RVA = "0x728150", Offset = "0x727150", VA = "0x180728150")]
	public void RegisterInteractableObjectAndChildren(InteractableObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007DB")]
	[Cpp2IlInjected.Address(RVA = "0x7282E0", Offset = "0x7272E0", VA = "0x1807282E0")]
	public void UnRegisterInteractableObjectAndChildren(InteractableObject obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007DC")]
	[Cpp2IlInjected.Address(RVA = "0x728470", Offset = "0x727470", VA = "0x180728470")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007DD")]
	[Cpp2IlInjected.Address(RVA = "0x728510", Offset = "0x727510", VA = "0x180728510")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007DE")]
	[Cpp2IlInjected.Address(RVA = "0x7285B0", Offset = "0x7275B0", VA = "0x1807285B0")]
	private void OnSceneLoaded(Scene scene, LoadSceneMode mode)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007DF")]
	[Cpp2IlInjected.Address(RVA = "0x7285C0", Offset = "0x7275C0", VA = "0x1807285C0")]
	private void ClearAllLists()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007E0")]
	[Cpp2IlInjected.Address(RVA = "0x728870", Offset = "0x727870", VA = "0x180728870")]
	private void UnregisterInteractableData(InteractableObjectData data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007E1")]
	[Cpp2IlInjected.Address(RVA = "0x728D30", Offset = "0x727D30", VA = "0x180728D30")]
	private void RegisterInteractableObjectData(InteractableObjectData data)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60007E2")]
	[Cpp2IlInjected.Address(RVA = "0x7291B0", Offset = "0x7281B0", VA = "0x1807291B0")]
	public InteractableObjectManager()
	{
	}
}
