using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game.Critters;

[Cpp2IlInjected.Token(Token = "0x200062E")]
public class CritterEscalationManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x200062F")]
	public enum RouteType
	{
		[Cpp2IlInjected.Token(Token = "0x400201F")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x4002020")]
		Wander,
		[Cpp2IlInjected.Token(Token = "0x4002021")]
		Attacking,
		[Cpp2IlInjected.Token(Token = "0x4002022")]
		Carrying,
		[Cpp2IlInjected.Token(Token = "0x4002023")]
		Killing
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001FF7")]
	public LayerMask ActorLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001FF8")]
	public LayerMask EnvironmentLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001FF9")]
	[Header("General")]
	public float roundTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4001FFA")]
	public Vector3 ValidTargetExtents;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001FFB")]
	public float RoundTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001FFC")]
	public AnimationCurve SpawnDelayWeighting;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001FFD")]
	public AnimationCurve IdleToWanderWeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001FFE")]
	public AnimationCurve AggressionScaling;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001FFF")]
	public AnimationCurve AttackPlayerChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002000")]
	public AnimationCurve AttackEnvironmentChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002001")]
	public float IdleToWanderValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4002002")]
	[Header("Bird Config")]
	public bool useBirds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002003")]
	public BirdActor[] birds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002004")]
	public int CritterGrabLimiter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4002005")]
	public float BirdStartingSearchDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002006")]
	public float BirdCollectiveAnger;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x4002007")]
	public float BirdCollectiveSearchDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002008")]
	public float BirdAttackEnvironmentChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x4002009")]
	public float BirdAttackPlayerChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x400200A")]
	public LayerMask BirdTargetLayerMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x400200B")]
	public MovementNode[] movementNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x400200C")]
	public MovementNode[] idleNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x400200D")]
	public MovementNode[] dropNodes;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x400200E")]
	public float birdSpawnHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x400200F")]
	public float birdSpawnDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4002010")]
	private int birdTriggerCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4002011")]
	public float birdMinStartDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4002012")]
	public float birdMaxStartDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4002013")]
	[Range(0f, 100f)]
	public float birdDropOnTargetChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4002014")]
	public MovementNode start;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4002015")]
	public MovementNode end;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4002016")]
	private float birdStartDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4002017")]
	private float ymin;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4002018")]
	private float ymax;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4002019")]
	private float xmin;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x400201A")]
	private float xmax;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE4")]
	[Cpp2IlInjected.Token(Token = "0x400201B")]
	private float zmin;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x400201C")]
	private float zmax;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x400201D")]
	private Dictionary<GameObject, AttackTargetTracker> AttackTargetTrackers;

	[Cpp2IlInjected.Token(Token = "0x600259F")]
	[Cpp2IlInjected.Address(RVA = "0x5EB920", Offset = "0x5EA920", VA = "0x1805EB920")]
	public void TestCase()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025A0")]
	[Cpp2IlInjected.Address(RVA = "0x5EBAC0", Offset = "0x5EAAC0", VA = "0x1805EBAC0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025A1")]
	[Cpp2IlInjected.Address(RVA = "0x5EC130", Offset = "0x5EB130", VA = "0x1805EC130")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025A2")]
	[Cpp2IlInjected.Address(RVA = "0x5EC230", Offset = "0x5EB230", VA = "0x1805EC230")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025A3")]
	[Cpp2IlInjected.Address(RVA = "0x5EC560", Offset = "0x5EB560", VA = "0x1805EC560")]
	private void SpawnBird()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025A4")]
	[Cpp2IlInjected.Address(RVA = "0x5EC5D0", Offset = "0x5EB5D0", VA = "0x1805EC5D0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025A5")]
	[Cpp2IlInjected.Address(RVA = "0x5EC840", Offset = "0x5EB840", VA = "0x1805EC840")]
	public MovementNode RequestNode(RouteType routeType)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025A6")]
	[Cpp2IlInjected.Address(RVA = "0x5EC990", Offset = "0x5EB990", VA = "0x1805EC990")]
	public MovementNode RequestClosestNodeOfType(RouteType routeType, Vector3 currentPos)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025A7")]
	[Cpp2IlInjected.Address(RVA = "0x5ECF20", Offset = "0x5EBF20", VA = "0x1805ECF20")]
	public bool FindNonActorTarget(Rigidbody MyRigidBody, float Range, [Out] InteractableObjectData foundTarget)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025A8")]
	[Cpp2IlInjected.Address(RVA = "0x5ED520", Offset = "0x5EC520", VA = "0x1805ED520")]
	public bool FindActorTarget(Rigidbody MyRigidBody, float Range, [Out] InteractableObjectData foundTarget)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025A9")]
	[Cpp2IlInjected.Address(RVA = "0x5EDC70", Offset = "0x5ECC70", VA = "0x1805EDC70")]
	public void RegisterCritterTarget(GameObject targetToRegister)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025AA")]
	[Cpp2IlInjected.Address(RVA = "0x5EDDD0", Offset = "0x5ECDD0", VA = "0x1805EDDD0")]
	public MovementNode GetAttackTargetNode(Vector3 critterPos, GameObject target, bool KillTarget)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025AB")]
	[Cpp2IlInjected.Address(RVA = "0x5EE170", Offset = "0x5ED170", VA = "0x1805EE170")]
	public void StopAttackingTarget(GameObject target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025AC")]
	[Cpp2IlInjected.Address(RVA = "0x5EE330", Offset = "0x5ED330", VA = "0x1805EE330")]
	public bool TargetValid(Vector3 targetPos)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60025AD")]
	[Cpp2IlInjected.Address(RVA = "0x5EE390", Offset = "0x5ED390", VA = "0x1805EE390")]
	public List<MovementNode> BirdRouteToTargetRecursive(Vector3 startPosition, Vector3 targetPosition)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025AE")]
	[Cpp2IlInjected.Address(RVA = "0x5EE5A0", Offset = "0x5ED5A0", VA = "0x1805EE5A0")]
	private MovementNode RequestClosestMovementNode(Vector3 position)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025AF")]
	[Cpp2IlInjected.Address(RVA = "0x5EE7D0", Offset = "0x5ED7D0", VA = "0x1805EE7D0")]
	public List<MovementNode> BirdRouteToTarget(Vector3 startPosition, Vector3 targetPosition)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025B0")]
	[Cpp2IlInjected.Address(RVA = "0x5EE850", Offset = "0x5ED850", VA = "0x1805EE850")]
	public List<MovementNode> BirdRouteToTarget(MovementNode startNode, Vector3 targetPosition)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025B1")]
	[Cpp2IlInjected.Address(RVA = "0x5EE8A0", Offset = "0x5ED8A0", VA = "0x1805EE8A0")]
	public List<MovementNode> BirdRouteToTarget(Vector3 startPosition, MovementNode targetNode)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025B2")]
	[Cpp2IlInjected.Address(RVA = "0x5EE9E0", Offset = "0x5ED9E0", VA = "0x1805EE9E0")]
	public List<MovementNode> BirdRouteToTarget(MovementNode startNode, MovementNode targetNode)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025B3")]
	[Cpp2IlInjected.Address(RVA = "0x5EEB00", Offset = "0x5EDB00", VA = "0x1805EEB00")]
	private List<MovementNode> BirdRouteNodeToNode(MovementNode startNode, MovementNode endNode)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60025B4")]
	[Cpp2IlInjected.Address(RVA = "0x5EEF00", Offset = "0x5EDF00", VA = "0x1805EEF00")]
	private void RecursiveNodeSearch(List<MovementNode> resultList, float distanceToTarget, MovementNode nodeToCheck, Vector3 targetPosition)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025B5")]
	[Cpp2IlInjected.Address(RVA = "0x5EF2B0", Offset = "0x5EE2B0", VA = "0x1805EF2B0")]
	private void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60025B6")]
	[Cpp2IlInjected.Address(RVA = "0x5EF440", Offset = "0x5EE440", VA = "0x1805EF440")]
	public CritterEscalationManager()
	{
	}
}
