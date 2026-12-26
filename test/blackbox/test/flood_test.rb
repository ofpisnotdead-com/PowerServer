# frozen_string_literal: true

require 'helper'

class FloodTest < Minitest::Test
  def test_known_bug_the_flood_filter_never_bans
    noisy = FakeServer.new(2703)
    60.times { noisy.send(MASTER, '\\echo\\x') }
    sleep 1

    game = FakeServer.new(2713)
    game.heartbeat(MASTER, statechanged: 1)
    refute_nil game.next_query(2)
  ensure
    noisy&.close
    game&.close
  end
end
