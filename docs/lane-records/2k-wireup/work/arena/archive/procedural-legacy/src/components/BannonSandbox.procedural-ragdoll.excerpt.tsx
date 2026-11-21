// ARCHIVED EXCERPT — REFERENCE ONLY. Bannon’s old procedural content, kept so it can always be revisited.
// Source file: src/components/BannonSandbox.tsx, lines 336-504 (buildPhysicalWrestler).
// What it is: the sandbox’s procedural ragdoll wrestler — capsule/sphere body parts built from Three.js
// geometry + Cannon.js physics bodies, jointed together. The "tube body" style of fighter.
// Archived 2026-11-18 into archive/procedural-legacy/ (see README.md there). Do not import this copy into the game.

  const buildPhysicalWrestler = (world: CANNON.World, scene: THREE.Scene) => {
    // Clean old parts
    ragdollParts.current.forEach(({ mesh }) => scene.remove(mesh));
    ragdollParts.current = [];
    ragdollConstraints.current = [];

    // Get active character skin colors from Slot 1 (Primary Player)
    const primarySlot = slots.find(s => s.id === 1);
    const character = rosterData.find(r => r.id === (primarySlot?.characterId || 'bannon'));
    const attire = character?.attires.find(a => a.id === (primarySlot?.attireId || 'classic'));
    const skinHexColor = attire?.color || '#000000';
    const accentHexColor = attire?.accent || '#f59e0b';

    // Materials
    const muscleMat = new THREE.MeshStandardMaterial({ 
      color: skinHexColor, 
      roughness: 0.3,
      metalness: 0.1
    });
    const gloveMat = new THREE.MeshStandardMaterial({ 
      color: accentHexColor, 
      roughness: 0.5,
      metalness: 0.3
    });
    const headMat = new THREE.MeshStandardMaterial({
      color: '#fbbf24', // golden yellow face plate
      roughness: 0.4
    });

    // Bone densities / dimensions
    const scale = character?.physicsScale || 1.1;

    // Helper to create bone
    const createBonePart = (
      name: string, 
      width: number, height: number, depth: number, 
      mass: number, 
      posX: number, posY: number, posZ: number,
      material: THREE.Material
    ) => {
      // Three Mesh
      const geo = new THREE.BoxGeometry(width, height, depth);
      const mesh = new THREE.Mesh(geo, material);
      mesh.castShadow = true;
      mesh.receiveShadow = true;
      scene.add(mesh);

      // Cannon body
      const shape = new CANNON.Box(new CANNON.Vec3(width / 2, height / 2, depth / 2));
      const body = new CANNON.Body({
        mass: mass,
        shape: shape,
        position: new CANNON.Vec3(posX, posY, posZ),
        linearDamping: 0.1,
        angularDamping: 0.1
      });
      world.addBody(body);

      ragdollParts.current.push({ mesh, body, name });
      return body;
    };

    // 1. Torso
    const torso = createBonePart('Torso', 0.8 * scale, 1.4 * scale, 0.4 * scale, 35, 0, 3.5, 0, muscleMat);

    // 2. Head
    const head = createBonePart('Head', 0.45 * scale, 0.45 * scale, 0.45 * scale, 5, 0, 4.6 * scale, 0, headMat);

    // 3. Upper Arms
    const lUpperArm = createBonePart('LeftUpperArm', 0.25 * scale, 0.7 * scale, 0.25 * scale, 5, -0.65 * scale, 3.5, 0, muscleMat);
    const rUpperArm = createBonePart('RightUpperArm', 0.25 * scale, 0.7 * scale, 0.25 * scale, 5, 0.65 * scale, 3.5, 0, muscleMat);

    // 4. Lower Arms (Gloves)
    const lLowerArm = createBonePart('LeftForeArm', 0.22 * scale, 0.6 * scale, 0.22 * scale, 4, -0.65 * scale, 2.7, 0, gloveMat);
    const rLowerArm = createBonePart('RightForeArm', 0.22 * scale, 0.6 * scale, 0.22 * scale, 4, 0.65 * scale, 2.7, 0, gloveMat);

    // 5. Thighs
    const lThigh = createBonePart('LeftThigh', 0.3 * scale, 0.9 * scale, 0.3 * scale, 12, -0.35 * scale, 2.1, 0, muscleMat);
    const rThigh = createBonePart('RightThigh', 0.3 * scale, 0.9 * scale, 0.3 * scale, 12, 0.35 * scale, 2.1, 0, muscleMat);

    // 6. Calves
    const lCalf = createBonePart('LeftCalf', 0.26 * scale, 0.8 * scale, 0.26 * scale, 8, -0.35 * scale, 1.1, 0, gloveMat);
    const rCalf = createBonePart('RightCalf', 0.26 * scale, 0.8 * scale, 0.26 * scale, 8, 0.35 * scale, 1.1, 0, gloveMat);

    // --- CONSTRAINTS (ConeTwist hinges mapping bones to joints) ---
    const addJointConstraint = (
      bodyA: CANNON.Body, bodyB: CANNON.Body,
      pivotA: CANNON.Vec3, pivotB: CANNON.Vec3,
      axisA: CANNON.Vec3, axisB: CANNON.Vec3,
      angle: number
    ) => {
      const constraint = new CANNON.ConeTwistConstraint(bodyA, bodyB, {
        pivotA, pivotB,
        axisA, axisB,
        angle: angle,
        collideConnected: false // Strictly exclude parent-child colliders to prevent jitter
      });
      world.addConstraint(constraint);
      
      ragdollConstraints.current.push({
        joint: constraint,
        targetRot: new CANNON.Quaternion(),
        initialLocalRot: bodyB.quaternion.mult(bodyA.quaternion.conjugate())
      });
    };

    // Head to Torso
    addJointConstraint(torso, head, 
      new CANNON.Vec3(0, 0.7 * scale, 0), new CANNON.Vec3(0, -0.22 * scale, 0),
      CANNON.Vec3.UNIT_Y, CANNON.Vec3.UNIT_Y,
      Math.PI / 6
    );

    // Left Arm to Torso
    addJointConstraint(torso, lUpperArm,
      new CANNON.Vec3(-0.45 * scale, 0.6 * scale, 0), new CANNON.Vec3(0, 0.35 * scale, 0),
      CANNON.Vec3.UNIT_X, CANNON.Vec3.UNIT_X,
      Math.PI / 3
    );

    // Right Arm to Torso
    addJointConstraint(torso, rUpperArm,
      new CANNON.Vec3(0.45 * scale, 0.6 * scale, 0), new CANNON.Vec3(0, 0.35 * scale, 0),
      CANNON.Vec3.UNIT_X, CANNON.Vec3.UNIT_X,
      Math.PI / 3
    );

    // Left Forearm to Upperarm
    addJointConstraint(lUpperArm, lLowerArm,
      new CANNON.Vec3(0, -0.35 * scale, 0), new CANNON.Vec3(0, 0.3 * scale, 0),
      CANNON.Vec3.UNIT_Y, CANNON.Vec3.UNIT_Y,
      Math.PI / 2
    );

    // Right Forearm to Upperarm
    addJointConstraint(rUpperArm, rLowerArm,
      new CANNON.Vec3(0, -0.35 * scale, 0), new CANNON.Vec3(0, 0.3 * scale, 0),
      CANNON.Vec3.UNIT_Y, CANNON.Vec3.UNIT_Y,
      Math.PI / 2
    );

    // Left Thigh to Torso
    addJointConstraint(torso, lThigh,
      new CANNON.Vec3(-0.3 * scale, -0.7 * scale, 0), new CANNON.Vec3(0, 0.45 * scale, 0),
      CANNON.Vec3.UNIT_Y, CANNON.Vec3.UNIT_Y,
      Math.PI / 4
    );

    // Right Thigh to Torso
    addJointConstraint(torso, rThigh,
      new CANNON.Vec3(0.3 * scale, -0.7 * scale, 0), new CANNON.Vec3(0, 0.45 * scale, 0),
      CANNON.Vec3.UNIT_Y, CANNON.Vec3.UNIT_Y,
      Math.PI / 4
    );

    // Left Calf to Thigh
    addJointConstraint(lThigh, lCalf,
      new CANNON.Vec3(0, -0.45 * scale, 0), new CANNON.Vec3(0, 0.4 * scale, 0),
      CANNON.Vec3.UNIT_X, CANNON.Vec3.UNIT_X,
      Math.PI / 2
    );

    // Right Calf to Thigh
    addJointConstraint(rThigh, rCalf,
      new CANNON.Vec3(0, -0.45 * scale, 0), new CANNON.Vec3(0, 0.4 * scale, 0),
      CANNON.Vec3.UNIT_X, CANNON.Vec3.UNIT_X,
      Math.PI / 2
    );
  };
