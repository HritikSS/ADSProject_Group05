// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  *read serial tester
  */
class ReadSerialTester extends AnyFlatSpec with ChiselScalatestTester {

  behavior of "ReadSerial"

  it should "receive a serial byte correctly" in {

    test(new ReadSerial) { dut =>

      // Apply reset
      dut.io.reset_n.poke(true.B)
      dut.io.rxd.poke(true.B)
      dut.clock.step()

      dut.io.reset_n.poke(false.B)

      // Send one byte, MSB first
      val byte = 0xB2 // 10110010

      // Start bit
      dut.io.rxd.poke(false.B)
      dut.clock.step()

      // Send 8 data bits
      for (i <- 7 to 0 by -1) {
        val bit = ((byte >> i) & 1) == 1

        dut.io.rxd.poke(bit.B)
        dut.clock.step()
      }

      // Check received byte
      dut.io.data.expect(byte.U)
      dut.io.valid.expect(true.B)

      // Return to idle
      dut.io.rxd.poke(true.B)
      dut.clock.step()

      dut.io.valid.expect(false.B)
    }
  }

  it should "receive two consecutive bytes" in {

    test(new ReadSerial) { dut =>

      dut.io.reset_n.poke(true.B)
      dut.io.rxd.poke(true.B)
      dut.clock.step()
      dut.io.reset_n.poke(false.B)

      val bytes = Seq(0xA5, 0x3C)

      for (byte <- bytes) {

        // Start bit
        dut.io.rxd.poke(false.B)
        dut.clock.step()

        // Send 8 data bits
        for (i <- 7 to 0 by -1) {
          val bit = ((byte >> i) & 1) == 1

          dut.io.rxd.poke(bit.B)
          dut.clock.step()
        }

        // Check output
        dut.io.data.expect(byte.U)
        dut.io.valid.expect(true.B)
      }

      // Return to idle
      dut.io.rxd.poke(true.B)
      dut.clock.step()

      dut.io.valid.expect(false.B)
    }
  }

  it should "abort an incomplete transmission on reset" in {

    test(new ReadSerial) { dut =>

      dut.io.reset_n.poke(true.B)
      dut.io.rxd.poke(true.B)
      dut.clock.step()
      dut.io.reset_n.poke(false.B)

      // Start transmission
      dut.io.rxd.poke(false.B)
      dut.clock.step()

      // Send only 3 data bits
      for (bit <- Seq(true, false, true)) {
        dut.io.rxd.poke(bit.B)
        dut.clock.step()
      }

      // Abort transmission
      dut.io.reset_n.poke(true.B)
      dut.clock.step()

      dut.io.valid.expect(false.B)

      dut.io.reset_n.poke(false.B)

      // Send a new complete byte
      val byte = 0x96

      dut.io.rxd.poke(false.B)
      dut.clock.step()

      for (i <- 7 to 0 by -1) {
        val bit = ((byte >> i) & 1) == 1

        dut.io.rxd.poke(bit.B)
        dut.clock.step()
      }

      dut.io.data.expect(byte.U)
      dut.io.valid.expect(true.B)
    }
  }

  it should "handle all-zero and all-one input bytes" in {

    test(new ReadSerial) { dut =>

      // Apply reset
      dut.io.reset_n.poke(true.B)
      dut.io.rxd.poke(true.B)
      dut.clock.step()

      dut.io.reset_n.poke(false.B)

      // Test all zeros and all ones
      val testBytes = Seq(
        0x00, // 00000000
        0xFF  // 11111111
      )

      for (byte <- testBytes) {

        // Send start bit
        dut.io.rxd.poke(false.B)
        dut.clock.step()

        // Send 8 data bits (MSB first)
        for (i <- 7 to 0 by -1) {

          val bit = ((byte >> i) & 1) == 1

          dut.io.rxd.poke(bit.B)
          dut.clock.step()
        }

        // Check received data
        dut.io.data.expect(byte.U)

        // Check valid signal
        dut.io.valid.expect(true.B)

        // Move to next clock cycle
        dut.io.rxd.poke(true.B)
        dut.clock.step()

        dut.io.valid.expect(false.B)
      }
    }
  }
}