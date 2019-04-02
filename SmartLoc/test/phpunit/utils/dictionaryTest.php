<?php

declare(strict_types = 1);

use PHPUnit\Framework\TestCase;

require __DIR__ . '/../../../src/php/utils/compression.php';

/**
 * Tests module compression.php
 * Tests all cases of location coordinate correctness check
 * @author Leszek
 */
class CompressionTest extends TestCase {

    public function testCoordEmpty() {
        $result = checkCoord('', 'first_coord');
        $this->assertContains('has empty coordinate', $result);
    }

    public function testCoordNoDot() {
        $result = checkCoord('12566', 'first_coord');
        $this->assertContains('has no dot in it', $result);
    }

    public function testCoordTooShort() {
        $result = checkCoord('0.12', 'first_coord');
        $this->assertContains('has incomplete decimal', $result);

        $result = checkCoord('15.12', 'first_coord');
        $this->assertContains('has incomplete decimal', $result);

        $result = checkCoord('285.124', 'first_coord');
        $this->assertContains('has incomplete decimal', $result);
    }

    public function testCoordTooLong() {
        $result = checkCoord('285.12456', 'first_coord');
        $this->assertContains('has to long decimal', $result);

        $result = checkCoord('0.000000', 'first_coord');
        $this->assertContains('has to long decimal', $result);
    }

    public function testCoordIsOk() {
        $result = checkCoord('0.1234', 'first_coord');
        $this->assertEmpty($result);

        $result = checkCoord('20.0000', 'first_coord');
        $this->assertEmpty($result);

        $result = checkCoord('180.0002', 'first_coord');
        $this->assertEmpty($result);
    }

}
