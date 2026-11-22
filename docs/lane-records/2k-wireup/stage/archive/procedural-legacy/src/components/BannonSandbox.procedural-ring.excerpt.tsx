// ARCHIVED EXCERPT — REFERENCE ONLY. Bannon’s old procedural content, kept so it can always be revisited.
// Source file: src/components/BannonSandbox.tsx, lines 133-201 (inside the scene-setup useEffect).
// What it is: the sandbox’s procedural Three.js ring — box-geometry mat, apron, cylinder posts, cylinder ropes.
// Archived 2026-11-18 into archive/procedural-legacy/ (see README.md there). Do not import this copy into the game.

    // Ground Canvas Ring Mat
    const ringMatSize = 10;
    const ringGeo = new THREE.BoxGeometry(ringMatSize, 0.5, ringMatSize);
    const ringMat = new THREE.MeshStandardMaterial({ 
      color: '#1e293b', // slate-800
      roughness: 0.6,
      metalness: 0.1
    });
    const ringMesh = new THREE.Mesh(ringGeo, ringMat);
    ringMesh.position.y = -0.25;
    ringMesh.receiveShadow = true;
    scene.add(ringMesh);

    // Physical mat body
    const groundBody = new CANNON.Body({
      mass: 0, // static
      shape: new CANNON.Box(new CANNON.Vec3(ringMatSize / 2, 0.25, ringMatSize / 2)),
      position: new CANNON.Vec3(0, -0.25, 0)
    });
    world.addBody(groundBody);

    // Ring Apron Canvas & Ropes
    const apronGeo = new THREE.BoxGeometry(ringMatSize + 0.8, 0.2, ringMatSize + 0.8);
    const apronMat = new THREE.MeshStandardMaterial({ color: '#0f172a', roughness: 0.9 });
    const apronMesh = new THREE.Mesh(apronGeo, apronMat);
    apronMesh.position.y = -0.36;
    scene.add(apronMesh);

    // Ring Posts
    const postGeo = new THREE.CylinderGeometry(0.12, 0.12, 2.8);
    const postMat = new THREE.MeshStandardMaterial({ color: '#ef4444', metalness: 0.8, roughness: 0.2 });
    const postsCoords = [
      [-5, 1.15, -5],
      [5, 1.15, -5],
      [-5, 1.15, 5],
      [5, 1.15, 5]
    ];
    postsCoords.forEach(([px, py, pz]) => {
      const pMesh = new THREE.Mesh(postGeo, postMat);
      pMesh.position.set(px, py, pz);
      scene.add(pMesh);
    });

    // Ring Ropes (cyan neon ropes)
    const ropeMat = new THREE.MeshBasicMaterial({ color: '#06b6d4' });
    const ropeHeights = [0.6, 1.3, 2.0];
    ropeHeights.forEach(h => {
      const ropeGeoX = new THREE.CylinderGeometry(0.02, 0.02, 10);
      const rx1 = new THREE.Mesh(ropeGeoX, ropeMat);
      rx1.rotation.z = Math.PI / 2;
      rx1.position.set(0, h, -5);
      scene.add(rx1);

      const rx2 = new THREE.Mesh(ropeGeoX, ropeMat);
      rx2.rotation.z = Math.PI / 2;
      rx2.position.set(0, h, 5);
      scene.add(rx2);

      const ropeGeoZ = new THREE.CylinderGeometry(0.02, 0.02, 10);
      const rz1 = new THREE.Mesh(ropeGeoZ, ropeMat);
      rz1.rotation.x = Math.PI / 2;
      rz1.position.set(-5, h, 0);
      scene.add(rz1);

      const rz2 = new THREE.Mesh(ropeGeoZ, ropeMat);
      rz2.rotation.x = Math.PI / 2;
      rz2.position.set(5, h, 0);
      scene.add(rz2);
    });
