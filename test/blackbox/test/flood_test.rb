# frozen_string_literal: true

require 'helper'
require 'net/http'

class FloodTest < Minitest::Test
  def test_a_flooding_host_is_banned
    noisy = FakeServer.new(2703)
    60.times { noisy.send(FLOOD, '\\echo\\x') }
    sleep 1

    game = FakeServer.new(2713)
    game.heartbeat(FLOOD, statechanged: 1)
    assert_nil game.next_query(2)
    assert_match(/^powerserver_bans_total\{reason="flood"\} 1$/, Net::HTTP.get(URI("http://#{FLOOD}:9300/metrics")))
  ensure
    noisy&.close
    game&.close
  end
end
